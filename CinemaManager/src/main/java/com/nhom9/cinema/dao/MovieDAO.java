package com.nhom9.cinema.dao;

import com.nhom9.cinema.model.Movie;
import com.nhom9.cinema.util.DBConnection;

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
        String sql = "UPDATE dbo.Movies SET Title = ?, Genre = ?, DurationMin = ?, BasePrice = ?, Status = ? WHERE MovieID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, movie.getTitle());
            ps.setNString(2, movie.getGenre());
            ps.setInt(3, movie.getDurationMin());
            ps.setBigDecimal(4, movie.getBasePrice());
            ps.setNString(5, movie.getStatus());
            ps.setInt(6, movie.getMovieId());
            return ps.executeUpdate() > 0;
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
