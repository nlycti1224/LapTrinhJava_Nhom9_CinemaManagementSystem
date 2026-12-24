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
        String sql = "INSERT INTO dbo.Rooms (RoomName, TotalSeats) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setNString(1, room.getRoomName());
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
        return -1;
    }

    /**
     * Thêm phòng mới và tự động sinh toàn bộ ghế (A1..rowChar+col) trong cùng 1 transaction.
     * 2 hàng cuối là ghế VIP (phụ thu 20.000đ), các hàng trước là ghế Thường (phụ thu 0đ).
     */
    public int insertWithSeats(Room room, int rows, int cols) throws Exception {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Số hàng và số ghế/hàng phải lớn hơn 0!");
        }
        int totalSeats = rows * cols;
        room.setTotalSeats(totalSeats);

        String insertRoomSql = "INSERT INTO dbo.Rooms (RoomName, TotalSeats) VALUES (?, ?)";
        String insertSeatSql = "INSERT INTO dbo.Seats (RoomID, SeatCode, SeatType, ExtraPrice) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int roomId = -1;
                try (PreparedStatement roomPs = conn.prepareStatement(insertRoomSql, Statement.RETURN_GENERATED_KEYS)) {
                    roomPs.setNString(1, room.getRoomName());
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
        String sql = "UPDATE dbo.Rooms SET RoomName = ?, TotalSeats = ? WHERE RoomID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, room.getRoomName());
            ps.setInt(2, room.getTotalSeats());
            ps.setInt(3, room.getRoomId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int roomId) throws Exception {
        String checkSql = "SELECT COUNT(*) FROM dbo.Showtimes WHERE RoomID = ?";
        String deleteSeatsSql = "DELETE FROM dbo.Seats WHERE RoomID = ?";
        String deleteRoomSql = "DELETE FROM dbo.Rooms WHERE RoomID = ?";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setInt(1, roomId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Không thể xóa phòng vì đang có suất chiếu liên kết!");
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

    private Room mapRow(ResultSet rs) throws SQLException {
        return new Room(
                rs.getInt("RoomID"),
                rs.getNString("RoomName"),
                rs.getInt("TotalSeats")
        );
    }
}
