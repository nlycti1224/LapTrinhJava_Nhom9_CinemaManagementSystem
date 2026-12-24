package com.nhom9.cinema.dao;

import com.nhom9.cinema.model.Showtime;
import com.nhom9.cinema.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng dbo.Showtimes trên SQL Server,
 * tích hợp kiểm tra chống trùng giờ chiếu trong cùng phòng.
 */
public class ShowtimeDAO {

    private static final String CONFLICT_MESSAGE =
            "Trùng lịch chiếu! Phòng này đã có suất chiếu khác trong khung giờ đã chọn.";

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
        try (Connection conn = DBConnection.getConnection()) {
            return hasScheduleConflict(conn, roomId, startTime, movieId, excludeShowtimeId);
        }
    }

    private boolean hasScheduleConflict(Connection conn, int roomId, LocalDateTime startTime, int movieId,
                                        Integer excludeShowtimeId) throws Exception {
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

        int excludeId = (excludeShowtimeId == null) ? -1 : excludeShowtimeId;
        Timestamp startTs = Timestamp.valueOf(startTime);

        String conflictSql =
                "SELECT COUNT(*) "
                + "FROM dbo.Showtimes s "
                + "JOIN dbo.Movies m ON s.MovieID = m.MovieID "
                + "WHERE s.RoomID = ? "
                + "  AND s.ShowtimeID <> ? "
                + "  AND s.StartTime < DATEADD(MINUTE, ?, ?) "
                + "  AND DATEADD(MINUTE, m.DurationMin, s.StartTime) > ?";

        try (PreparedStatement ps = conn.prepareStatement(conflictSql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, excludeId);
            ps.setInt(3, newDurationMin);
            ps.setTimestamp(4, startTs);
            ps.setTimestamp(5, startTs);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int insert(Showtime showtime) throws Exception {
        String sql = "INSERT INTO dbo.Showtimes (MovieID, RoomID, StartTime, TicketPrice) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            if (hasScheduleConflict(conn, showtime.getRoomId(), showtime.getStartTime(), showtime.getMovieId(), null)) {
                throw new IllegalStateException(CONFLICT_MESSAGE);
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
        String sql = "UPDATE dbo.Showtimes SET MovieID = ?, RoomID = ?, StartTime = ?, TicketPrice = ? WHERE ShowtimeID = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (hasScheduleConflict(conn, showtime.getRoomId(), showtime.getStartTime(),
                    showtime.getMovieId(), showtime.getShowtimeId())) {
                throw new IllegalStateException(CONFLICT_MESSAGE);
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
