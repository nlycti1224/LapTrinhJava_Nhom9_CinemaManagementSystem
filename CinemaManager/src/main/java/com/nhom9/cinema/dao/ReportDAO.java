package com.nhom9.cinema.dao;

import com.nhom9.cinema.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO truy vấn thống kê doanh thu từ SQL Server (CinemaDB) bằng SUM, COUNT, GROUP BY.
 */
public class ReportDAO {

    public static class MovieRevenueRow {
        private final int movieId;
        private final String movieTitle;
        private final int showtimeCount;
        private final int ticketsSold;
        private final BigDecimal totalRevenue;

        public MovieRevenueRow(int movieId, String movieTitle, int showtimeCount, int ticketsSold, BigDecimal totalRevenue) {
            this.movieId = movieId;
            this.movieTitle = movieTitle;
            this.showtimeCount = showtimeCount;
            this.ticketsSold = ticketsSold;
            this.totalRevenue = totalRevenue;
        }

        public int getMovieId() { return movieId; }
        public String getMovieTitle() { return movieTitle; }
        public int getShowtimeCount() { return showtimeCount; }
        public int getTicketsSold() { return ticketsSold; }
        public BigDecimal getTotalRevenue() { return totalRevenue; }
    }

    public List<MovieRevenueRow> getRevenueByMovie(LocalDate fromDate, LocalDate toDate) throws Exception {
        String sql = "SELECT m.MovieID, m.Title, "
                + "COUNT(DISTINCT s.ShowtimeID) AS ShowtimeCount, "
                + "COUNT(t.TicketID) AS TicketsSold, "
                + "ISNULL(SUM(t.Price), 0) AS TotalRevenue "
                + "FROM dbo.Tickets t "
                + "INNER JOIN dbo.Showtimes s ON t.ShowtimeID = s.ShowtimeID "
                + "INNER JOIN dbo.Movies m ON s.MovieID = m.MovieID "
                + "WHERE t.BookedAt >= ? AND t.BookedAt < ? "
                + "GROUP BY m.MovieID, m.Title "
                + "ORDER BY TotalRevenue DESC, TicketsSold DESC, m.Title ASC";

        List<MovieRevenueRow> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(fromDate.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(toDate.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new MovieRevenueRow(
                            rs.getInt("MovieID"),
                            rs.getString("Title"),
                            rs.getInt("ShowtimeCount"),
                            rs.getInt("TicketsSold"),
                            rs.getBigDecimal("TotalRevenue")
                    ));
                }
            }
        }
        return rows;
    }

    public LocalDate[] getBookedDateRange() throws Exception {
        String sql = "SELECT CAST(MIN(BookedAt) AS DATE) AS MinDate, CAST(MAX(BookedAt) AS DATE) AS MaxDate FROM dbo.Tickets";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Date minD = rs.getDate("MinDate");
                Date maxD = rs.getDate("MaxDate");
                if (minD != null && maxD != null) {
                    return new LocalDate[]{minD.toLocalDate(), maxD.toLocalDate()};
                }
            }
        }
        return null;
    }
}
