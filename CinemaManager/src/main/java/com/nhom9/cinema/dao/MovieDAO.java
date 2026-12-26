package com.nhom9.cinema.dao;

import com.nhom9.cinema.model.Movie;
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
 * DAO thao tác dữ liệu bảng dbo.Movies trên SQL Server.
 */
public class MovieDAO {

    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999");

    private static final String BASE_SELECT =
            "SELECT MovieID, Title, Genre, DurationMin, BasePrice, Status FROM dbo.Movies";

    public List<Movie> getAll() throws Exception {
        String sql = BASE_SELECT + " ORDER BY MovieID";
        List<Movie> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Movie findById(int movieId) throws Exception {
        String sql = BASE_SELECT + " WHERE MovieID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Movie> search(String keyword) throws Exception {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        String pattern = "%" + keyword.trim() + "%";
        String sql = BASE_SELECT
                + " WHERE Title LIKE ? OR Genre LIKE ? OR Status LIKE ? OR CAST(MovieID AS NVARCHAR(20)) LIKE ?"
                + " ORDER BY MovieID";
        List<Movie> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            ps.setNString(3, pattern);
            ps.setNString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int insert(Movie movie) throws Exception {
        validateMovie(movie);
        String sql = "INSERT INTO dbo.Movies (Title, Genre, DurationMin, BasePrice, Status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setNString(1, movie.getTitle());
            ps.setNString(2, movie.getGenre());
            ps.setInt(3, movie.getDurationMin());
            ps.setBigDecimal(4, movie.getBasePrice());
            ps.setNString(5, movie.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    movie.setMovieId(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(Movie movie) throws Exception {
        validateMovie(movie);
        if (movie.getMovieId() <= 0) {
            throw new IllegalArgumentException("Mã phim không hợp lệ!");
        }
        String conflictSql =
                "SELECT COUNT(*) "
                + "FROM dbo.Showtimes s1 "
                + "JOIN dbo.Showtimes s2 ON s1.RoomID = s2.RoomID AND s1.ShowtimeID <> s2.ShowtimeID "
                + "JOIN dbo.Movies m2 ON s2.MovieID = m2.MovieID "
                + "WHERE s1.MovieID = ? "
                + "  AND s1.StartTime < DATEADD(MINUTE, CASE WHEN s2.MovieID = ? THEN ? ELSE m2.DurationMin END, s2.StartTime) "
                + "  AND DATEADD(MINUTE, ?, s1.StartTime) > s2.StartTime";
        String sql = "UPDATE dbo.Movies SET Title = ?, Genre = ?, DurationMin = ?, BasePrice = ?, Status = ? WHERE MovieID = ?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement checkPs = conn.prepareStatement(conflictSql)) {
                checkPs.setInt(1, movie.getMovieId());
                checkPs.setInt(2, movie.getMovieId());
                checkPs.setInt(3, movie.getDurationMin());
                checkPs.setInt(4, movie.getDurationMin());
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException(
                                "Không thể thay đổi thời lượng phim vì sẽ gây trùng giờ các suất chiếu đã lên lịch trong cùng phòng!"
                        );
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, movie.getTitle());
                ps.setNString(2, movie.getGenre());
                ps.setInt(3, movie.getDurationMin());
                ps.setBigDecimal(4, movie.getBasePrice());
                ps.setNString(5, movie.getStatus());
                ps.setInt(6, movie.getMovieId());
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean delete(int movieId) throws Exception {
        String checkSql = "SELECT COUNT(*) FROM dbo.Showtimes WHERE MovieID = ?";
        String deleteSql = "DELETE FROM dbo.Movies WHERE MovieID = ?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setInt(1, movieId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Không thể xóa phim vì đang có suất chiếu liên kết!");
                    }
                }
            }
            try (PreparedStatement deletePs = conn.prepareStatement(deleteSql)) {
                deletePs.setInt(1, movieId);
                return deletePs.executeUpdate() > 0;
            }
        }
    }

    private void validateMovie(Movie movie) {
        if (movie == null) {
            throw new IllegalArgumentException("Dữ liệu phim không hợp lệ!");
        }
        String title = movie.getTitle() == null ? "" : movie.getTitle().trim();
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Tên phim không được để trống!");
        }
        if (title.length() > 200) {
            throw new IllegalArgumentException("Tên phim tối đa 200 ký tự!");
        }

        String genre = movie.getGenre() == null ? "" : movie.getGenre().trim();
        if (genre.isEmpty()) {
            throw new IllegalArgumentException("Thể loại phim không được để trống!");
        }
        if (genre.length() > 100) {
            throw new IllegalArgumentException("Thể loại tối đa 100 ký tự!");
        }

        if (movie.getDurationMin() <= 0) {
            throw new IllegalArgumentException("Thời lượng phim phải lớn hơn 0 phút (không được âm hoặc bằng 0)!");
        }
        if (movie.getDurationMin() > 600) {
            throw new IllegalArgumentException("Thời lượng phim tối đa 600 phút!");
        }

        BigDecimal basePrice = movie.getBasePrice();
        if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Giá cơ bản phải lớn hơn 0 (không được âm hoặc bằng 0)!");
        }
        if (basePrice.compareTo(MAX_PRICE) > 0) {
            throw new IllegalArgumentException("Giá cơ bản vượt quá giới hạn cho phép!");
        }

        String status = movie.getStatus() == null ? "" : movie.getStatus().trim();
        if (status.isEmpty()) {
            throw new IllegalArgumentException("Trạng thái phim không được để trống!");
        }
        if (status.length() > 50) {
            throw new IllegalArgumentException("Trạng thái tối đa 50 ký tự!");
        }

        movie.setTitle(title);
        movie.setGenre(genre);
        movie.setStatus(status);
    }

    private Movie mapRow(ResultSet rs) throws SQLException {
        return new Movie(
                rs.getInt("MovieID"),
                rs.getNString("Title"),
                rs.getNString("Genre"),
                rs.getInt("DurationMin"),
                rs.getBigDecimal("BasePrice"),
                rs.getNString("Status")
        );
    }
}
