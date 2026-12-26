package com.nhom9.cinema.dao;

import com.nhom9.cinema.model.Showtime;
import com.nhom9.cinema.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng dbo.Showtimes trên SQL Server,
 * tích hợp kiểm tra chống trùng giờ chiếu trong cùng phòng và validate dữ liệu đầu vào.
 */
public class ShowtimeDAO {

    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private static final String BASE_SELECT =
            "SELECT s.ShowtimeID, s.MovieID, s.RoomID, s.StartTime, s.TicketPrice, "
            + "m.Title AS MovieTitle, m.DurationMin AS MovieDurationMin, r.RoomName AS RoomName "
            + "FROM dbo.Showtimes s "
            + "JOIN dbo.Movies m ON s.MovieID = m.MovieID "
            + "JOIN dbo.Rooms r ON s.RoomID = r.RoomID";

    public List<Showtime> getAll() throws Exception {
        String sql = BASE_SELECT + " ORDER BY s.StartTime ASC, s.ShowtimeID ASC";
        List<Showtime> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Showtime findById(int showtimeId) throws Exception {
        String sql = BASE_SELECT + " WHERE s.ShowtimeID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, showtimeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Showtime> search(LocalDate date, Integer movieId, Integer roomId, String keyword) throws Exception {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (date != null) {
            sql.append(" AND CAST(s.StartTime AS DATE) = ?");
            params.add(Date.valueOf(date));
        }
        if (movieId != null) {
            sql.append(" AND s.MovieID = ?");
            params.add(movieId);
        }
        if (roomId != null) {
            sql.append(" AND s.RoomID = ?");
            params.add(roomId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim() + "%";
            sql.append(" AND (m.Title LIKE ? OR r.RoomName LIKE ? OR CAST(s.ShowtimeID AS NVARCHAR(20)) LIKE ?)");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append(" ORDER BY s.StartTime ASC, s.ShowtimeID ASC");

        List<Showtime> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                int idx = i + 1;
                if (p instanceof Date d) {
                    ps.setDate(idx, d);
                } else if (p instanceof Integer val) {
                    ps.setInt(idx, val);
                } else if (p instanceof String s) {
                    ps.setNString(idx, s);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Kiểm tra xem suất chiếu (roomId, startTime, duration của movieId) có bị trùng giờ
     * với bất kỳ suất chiếu nào khác trong cùng phòng hay không.
     *
     * Điều kiện giao nhau giữa khoảng [existingStart, existingEnd) và [newStart, newEnd):
     *   existingStart < newEnd  AND  existingEnd > newStart
     */
    public boolean hasScheduleConflict(int roomId, LocalDateTime startTime, int movieId, Integer excludeShowtimeId)
            throws Exception {
        if (startTime == null) {
            throw new IllegalArgumentException("Thời gian bắt đầu suất chiếu không được để trống!");
        }
        try (Connection conn = DBConnection.getConnection()) {
            return findConflictDetail(conn, roomId, startTime, movieId, excludeShowtimeId) != null;
        }
    }

    private String findConflictDetail(Connection conn, int roomId, LocalDateTime startTime, int movieId,
                                      Integer excludeShowtimeId) throws Exception {
        ensureRoomExists(conn, roomId);

        int newDurationMin;
        String durationSql = "SELECT DurationMin FROM dbo.Movies WHERE MovieID = ?";
        try (PreparedStatement durPs = conn.prepareStatement(durationSql)) {
            durPs.setInt(1, movieId);
            try (ResultSet rs = durPs.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Không tìm thấy phim với MovieID = " + movieId);
                }
                newDurationMin = rs.getInt("DurationMin");
            }
        }
        if (newDurationMin <= 0) {
            throw new IllegalArgumentException("Thời lượng phim không hợp lệ (phải > 0 phút)!");
        }

        int excludeId = (excludeShowtimeId == null) ? -1 : excludeShowtimeId;
        Timestamp startTs = Timestamp.valueOf(startTime);

        String conflictSql =
                "SELECT TOP 1 s.ShowtimeID, m.Title, s.StartTime, m.DurationMin "
                + "FROM dbo.Showtimes s "
                + "JOIN dbo.Movies m ON s.MovieID = m.MovieID "
                + "WHERE s.RoomID = ? "
                + "  AND s.ShowtimeID <> ? "
                + "  AND s.StartTime < DATEADD(MINUTE, ?, ?) "
                + "  AND DATEADD(MINUTE, m.DurationMin, s.StartTime) > ? "
                + "ORDER BY s.StartTime ASC";

        try (PreparedStatement ps = conn.prepareStatement(conflictSql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, excludeId);
            ps.setInt(3, newDurationMin);
            ps.setTimestamp(4, startTs);
            ps.setTimestamp(5, startTs);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int conflictId = rs.getInt("ShowtimeID");
                    String title = rs.getNString("Title");
                    LocalDateTime conflictStart = rs.getTimestamp("StartTime").toLocalDateTime();
                    int conflictDur = rs.getInt("DurationMin");
                    LocalDateTime conflictEnd = conflictStart.plusMinutes(conflictDur);
                    return "Trùng lịch chiếu! Phòng này đã có suất #" + conflictId
                            + " (" + title + ": "
                            + conflictStart.toLocalTime().format(TIME_FMT) + " - "
                            + conflictEnd.toLocalTime().format(TIME_FMT)
                            + " ngày " + conflictStart.toLocalDate().format(DATE_FMT) + ").";
                }
            }
        }
        return null;
    }

    public int insert(Showtime showtime) throws Exception {
        validateShowtime(showtime);
        String sql = "INSERT INTO dbo.Showtimes (MovieID, RoomID, StartTime, TicketPrice) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            String conflictDetail = findConflictDetail(conn, showtime.getRoomId(), showtime.getStartTime(),
                    showtime.getMovieId(), null);
            if (conflictDetail != null) {
                throw new IllegalStateException(conflictDetail);
            }
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, showtime.getMovieId());
                ps.setInt(2, showtime.getRoomId());
                ps.setTimestamp(3, Timestamp.valueOf(showtime.getStartTime()));
                ps.setBigDecimal(4, showtime.getTicketPrice());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int generatedId = keys.getInt(1);
                        showtime.setShowtimeId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return -1;
    }

    public boolean update(Showtime showtime) throws Exception {
        validateShowtime(showtime);
        if (showtime.getShowtimeId() <= 0) {
            throw new IllegalArgumentException("Mã suất chiếu không hợp lệ!");
        }
        String currentRoomSql = "SELECT RoomID FROM dbo.Showtimes WHERE ShowtimeID = ?";
        String checkTicketsSql = "SELECT COUNT(*) FROM dbo.Tickets WHERE ShowtimeID = ?";
        String sql = "UPDATE dbo.Showtimes SET MovieID = ?, RoomID = ?, StartTime = ?, TicketPrice = ? WHERE ShowtimeID = ?";

        try (Connection conn = DBConnection.getConnection()) {
            Integer existingRoomId = null;
            try (PreparedStatement roomPs = conn.prepareStatement(currentRoomSql)) {
                roomPs.setInt(1, showtime.getShowtimeId());
                try (ResultSet rs = roomPs.executeQuery()) {
                    if (rs.next()) {
                        existingRoomId = rs.getInt("RoomID");
                    }
                }
            }
            if (existingRoomId != null && existingRoomId != showtime.getRoomId()) {
                try (PreparedStatement tPs = conn.prepareStatement(checkTicketsSql)) {
                    tPs.setInt(1, showtime.getShowtimeId());
                    try (ResultSet rs = tPs.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new IllegalStateException("Không thể đổi phòng chiếu vì suất chiếu này đã có vé được bán!");
                        }
                    }
                }
            }

            String conflictDetail = findConflictDetail(conn, showtime.getRoomId(), showtime.getStartTime(),
                    showtime.getMovieId(), showtime.getShowtimeId());
            if (conflictDetail != null) {
                throw new IllegalStateException(conflictDetail);
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, showtime.getMovieId());
                ps.setInt(2, showtime.getRoomId());
                ps.setTimestamp(3, Timestamp.valueOf(showtime.getStartTime()));
                ps.setBigDecimal(4, showtime.getTicketPrice());
                ps.setInt(5, showtime.getShowtimeId());
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean delete(int showtimeId) throws Exception {
        String checkSql = "SELECT COUNT(*) FROM dbo.Tickets WHERE ShowtimeID = ?";
        String deleteSql = "DELETE FROM dbo.Showtimes WHERE ShowtimeID = ?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setInt(1, showtimeId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Không thể hủy suất chiếu vì đã có vé được bán!");
                    }
                }
            }
            try (PreparedStatement deletePs = conn.prepareStatement(deleteSql)) {
                deletePs.setInt(1, showtimeId);
                return deletePs.executeUpdate() > 0;
            }
        }
    }

    private void validateShowtime(Showtime showtime) {
        if (showtime == null) {
            throw new IllegalArgumentException("Dữ liệu suất chiếu không hợp lệ!");
        }
        if (showtime.getMovieId() <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn phim hợp lệ!");
        }
        if (showtime.getRoomId() <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn phòng chiếu hợp lệ!");
        }
        if (showtime.getStartTime() == null) {
            throw new IllegalArgumentException("Thời gian bắt đầu suất chiếu không được để trống!");
        }
        BigDecimal price = showtime.getTicketPrice();
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Giá vé phải lớn hơn 0 (không được âm hoặc bằng 0)!");
        }
        if (price.compareTo(MAX_PRICE) > 0) {
            throw new IllegalArgumentException("Giá vé vượt quá giới hạn cho phép!");
        }
    }

    private void ensureRoomExists(Connection conn, int roomId) throws SQLException {
        String sql = "SELECT 1 FROM dbo.Rooms WHERE RoomID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Không tìm thấy phòng chiếu với RoomID = " + roomId);
                }
            }
        }
    }

    private Showtime mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("StartTime");
        Showtime showtime = new Showtime(
                rs.getInt("ShowtimeID"),
                rs.getInt("MovieID"),
                rs.getInt("RoomID"),
                ts == null ? null : ts.toLocalDateTime(),
                rs.getBigDecimal("TicketPrice")
        );
        showtime.setMovieTitle(rs.getNString("MovieTitle"));
        showtime.setMovieDurationMin(rs.getInt("MovieDurationMin"));
        showtime.setRoomName(rs.getNString("RoomName"));
        return showtime;
    }
}
