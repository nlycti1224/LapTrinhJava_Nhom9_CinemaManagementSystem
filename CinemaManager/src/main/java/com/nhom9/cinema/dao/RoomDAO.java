package com.nhom9.cinema.dao;

import com.nhom9.cinema.model.Room;
import com.nhom9.cinema.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng dbo.Rooms (và sinh/xóa ghế liên quan trong dbo.Seats) trên SQL Server.
 */
public class RoomDAO {

    private static final String BASE_SELECT =
            "SELECT RoomID, RoomName, TotalSeats FROM dbo.Rooms";

    public List<Room> getAll() throws Exception {
        String sql = BASE_SELECT + " ORDER BY RoomID";
        List<Room> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Room findById(int roomId) throws Exception {
        String sql = BASE_SELECT + " WHERE RoomID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Room> search(String keyword) throws Exception {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        String pattern = "%" + keyword.trim() + "%";
        String sql = BASE_SELECT
                + " WHERE RoomName LIKE ? OR CAST(RoomID AS NVARCHAR(20)) LIKE ? OR CAST(TotalSeats AS NVARCHAR(20)) LIKE ?"
                + " ORDER BY RoomID";
        List<Room> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            ps.setNString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int insert(Room room) throws Exception {
        if (room == null) {
            throw new IllegalArgumentException("Dữ liệu phòng chiếu không hợp lệ!");
        }
        String roomName = validateRoomName(room.getRoomName());
        if (room.getTotalSeats() <= 0) {
            throw new IllegalArgumentException("Tổng số ghế phải lớn hơn 0!");
        }
        room.setRoomName(roomName);

        String sql = "INSERT INTO dbo.Rooms (RoomName, TotalSeats) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            ensureUniqueRoomName(conn, roomName, -1);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setNString(1, roomName);
                ps.setInt(2, room.getTotalSeats());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int generatedId = keys.getInt(1);
                        room.setRoomId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Thêm phòng mới và tự động sinh toàn bộ ghế (A1..rowChar+col) trong cùng 1 transaction.
     * 2 hàng cuối là ghế VIP (phụ thu 20.000đ), các hàng trước là ghế Thường (phụ thu 0đ).
     */
    public int insertWithSeats(Room room, int rows, int cols) throws Exception {
        if (room == null) {
            throw new IllegalArgumentException("Dữ liệu phòng chiếu không hợp lệ!");
        }
        String roomName = validateRoomName(room.getRoomName());
        validateSeatGrid(rows, cols);
        int totalSeats = rows * cols;
        room.setRoomName(roomName);
        room.setTotalSeats(totalSeats);

        String insertRoomSql = "INSERT INTO dbo.Rooms (RoomName, TotalSeats) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            ensureUniqueRoomName(conn, roomName, -1);
            conn.setAutoCommit(false);
            try {
                int roomId = -1;
                try (PreparedStatement roomPs = conn.prepareStatement(insertRoomSql, Statement.RETURN_GENERATED_KEYS)) {
                    roomPs.setNString(1, roomName);
                    roomPs.setInt(2, totalSeats);
                    roomPs.executeUpdate();
                    try (ResultSet keys = roomPs.getGeneratedKeys()) {
                        if (keys.next()) {
                            roomId = keys.getInt(1);
                        }
                    }
                }
                if (roomId <= 0) {
                    throw new SQLException("Không thể lấy RoomID vừa tạo.");
                }

                insertSeatsForRoom(conn, roomId, rows, cols);

                conn.commit();
                room.setRoomId(roomId);
                return roomId;
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean update(Room room) throws Exception {
        if (room == null) {
            throw new IllegalArgumentException("Dữ liệu phòng chiếu không hợp lệ!");
        }
        if (room.getRoomId() <= 0) {
            throw new IllegalArgumentException("Mã phòng chiếu không hợp lệ!");
        }
        String roomName = validateRoomName(room.getRoomName());
        if (room.getTotalSeats() <= 0) {
            throw new IllegalArgumentException("Tổng số ghế phải lớn hơn 0!");
        }
        room.setRoomName(roomName);

        String sql = "UPDATE dbo.Rooms SET RoomName = ?, TotalSeats = ? WHERE RoomID = ?";
        try (Connection conn = DBConnection.getConnection()) {
            ensureUniqueRoomName(conn, roomName, room.getRoomId());
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, roomName);
                ps.setInt(2, room.getTotalSeats());
                ps.setInt(3, room.getRoomId());
                return ps.executeUpdate() > 0;
            }
        }
    }

    /**
     * Cập nhật phòng chiếu và đồng bộ lại sơ đồ ghế khi đổi số ghế (chỉ cho phép đổi số ghế nếu
     * phòng chưa có suất chiếu hoặc vé liên kết).
     */
    public boolean updateWithSeats(Room room, int rows, int cols) throws Exception {
        if (room == null) {
            throw new IllegalArgumentException("Dữ liệu phòng chiếu không hợp lệ!");
        }
        if (room.getRoomId() <= 0) {
            throw new IllegalArgumentException("Mã phòng chiếu không hợp lệ!");
        }
        String roomName = validateRoomName(room.getRoomName());
        validateSeatGrid(rows, cols);
        int newTotalSeats = rows * cols;
        room.setRoomName(roomName);
        room.setTotalSeats(newTotalSeats);

        String selectSql = "SELECT TotalSeats FROM dbo.Rooms WHERE RoomID = ?";
        String updateSql = "UPDATE dbo.Rooms SET RoomName = ?, TotalSeats = ? WHERE RoomID = ?";
        String deleteSeatsSql = "DELETE FROM dbo.Seats WHERE RoomID = ?";

        try (Connection conn = DBConnection.getConnection()) {
            ensureUniqueRoomName(conn, roomName, room.getRoomId());
            conn.setAutoCommit(false);
            try {
                int currentTotalSeats;
                try (PreparedStatement selPs = conn.prepareStatement(selectSql)) {
                    selPs.setInt(1, room.getRoomId());
                    try (ResultSet rs = selPs.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        currentTotalSeats = rs.getInt("TotalSeats");
                    }
                }

                if (newTotalSeats != currentTotalSeats) {
                    if (hasLinkedShowtimesOrTickets(conn, room.getRoomId())) {
                        throw new IllegalStateException(
                                "Không thể thay đổi số lượng ghế vì phòng đã có suất chiếu hoặc vé liên kết! Bạn chỉ có thể đổi tên phòng."
                        );
                    }
                    try (PreparedStatement delPs = conn.prepareStatement(deleteSeatsSql)) {
                        delPs.setInt(1, room.getRoomId());
                        delPs.executeUpdate();
                    }
                    insertSeatsForRoom(conn, room.getRoomId(), rows, cols);
                }

                int affected;
                try (PreparedStatement updPs = conn.prepareStatement(updateSql)) {
                    updPs.setNString(1, roomName);
                    updPs.setInt(2, newTotalSeats);
                    updPs.setInt(3, room.getRoomId());
                    affected = updPs.executeUpdate();
                }

                conn.commit();
                return affected > 0;
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean delete(int roomId) throws Exception {
        String checkShowtimesSql = "SELECT COUNT(*) FROM dbo.Showtimes WHERE RoomID = ?";
        String checkTicketsSql =
                "SELECT COUNT(*) FROM dbo.Tickets t JOIN dbo.Seats s ON t.SeatID = s.SeatID WHERE s.RoomID = ?";
        String deleteSeatsSql = "DELETE FROM dbo.Seats WHERE RoomID = ?";
        String deleteRoomSql = "DELETE FROM dbo.Rooms WHERE RoomID = ?";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement checkPs = conn.prepareStatement(checkShowtimesSql)) {
                checkPs.setInt(1, roomId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Không thể xóa phòng vì đang có suất chiếu liên kết!");
                    }
                }
            }
            try (PreparedStatement checkTicketPs = conn.prepareStatement(checkTicketsSql)) {
                checkTicketPs.setInt(1, roomId);
                try (ResultSet rs = checkTicketPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Không thể xóa phòng vì đang có vé liên kết!");
                    }
                }
            }

            conn.setAutoCommit(false);
            try {
                try (PreparedStatement seatPs = conn.prepareStatement(deleteSeatsSql)) {
                    seatPs.setInt(1, roomId);
                    seatPs.executeUpdate();
                }
                int affected;
                try (PreparedStatement roomPs = conn.prepareStatement(deleteRoomSql)) {
                    roomPs.setInt(1, roomId);
                    affected = roomPs.executeUpdate();
                }
                conn.commit();
                return affected > 0;
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private String validateRoomName(String rawName) {
        String roomName = rawName == null ? "" : rawName.trim();
        if (roomName.isEmpty()) {
            throw new IllegalArgumentException("Tên phòng chiếu không được để trống!");
        }
        if (roomName.length() > 50) {
            throw new IllegalArgumentException("Tên phòng chiếu tối đa 50 ký tự!");
        }
        return roomName;
    }

    private void validateSeatGrid(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Số hàng và số ghế/hàng phải lớn hơn 0!");
        }
        if (rows > 26) {
            throw new IllegalArgumentException("Số hàng ghế tối đa 26 (A-Z)!");
        }
        if (cols > 50) {
            throw new IllegalArgumentException("Số ghế/hàng tối đa 50!");
        }
    }

    private void ensureUniqueRoomName(Connection conn, String roomName, int excludeRoomId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.Rooms WHERE LOWER(LTRIM(RTRIM(RoomName))) = LOWER(?) AND RoomID <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, roomName);
            ps.setInt(2, excludeRoomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalStateException("Tên phòng chiếu đã tồn tại! Vui lòng đặt tên khác.");
                }
            }
        }
    }

    private boolean hasLinkedShowtimesOrTickets(Connection conn, int roomId) throws SQLException {
        String showtimeSql = "SELECT COUNT(*) FROM dbo.Showtimes WHERE RoomID = ?";
        try (PreparedStatement ps = conn.prepareStatement(showtimeSql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return true;
                }
            }
        }
        String ticketSql = "SELECT COUNT(*) FROM dbo.Tickets t JOIN dbo.Seats s ON t.SeatID = s.SeatID WHERE s.RoomID = ?";
        try (PreparedStatement ps = conn.prepareStatement(ticketSql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void insertSeatsForRoom(Connection conn, int roomId, int rows, int cols) throws SQLException {
        String insertSeatSql = "INSERT INTO dbo.Seats (RoomID, SeatCode, SeatType, ExtraPrice) VALUES (?, ?, ?, ?)";
        int vipStartRow = Math.max(0, rows - 2);
        BigDecimal vipExtra = new BigDecimal("20000");
        BigDecimal regularExtra = BigDecimal.ZERO;

        try (PreparedStatement seatPs = conn.prepareStatement(insertSeatSql)) {
            for (int r = 0; r < rows; r++) {
                char rowChar = (char) ('A' + r);
                boolean isVip = r >= vipStartRow;
                String seatType = isVip ? "VIP" : "Thường";
                BigDecimal extraPrice = isVip ? vipExtra : regularExtra;
                for (int c = 1; c <= cols; c++) {
                    seatPs.setInt(1, roomId);
                    seatPs.setNString(2, String.valueOf(rowChar) + c);
                    seatPs.setNString(3, seatType);
                    seatPs.setBigDecimal(4, extraPrice);
                    seatPs.addBatch();
                }
            }
            seatPs.executeBatch();
        }
    }

    private Room mapRow(ResultSet rs) throws SQLException {
        return new Room(
                rs.getInt("RoomID"),
                rs.getNString("RoomName"),
                rs.getInt("TotalSeats")
        );
    }
}
