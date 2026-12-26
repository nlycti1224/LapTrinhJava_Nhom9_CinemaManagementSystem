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
 * DAO truy vấn thống kê doanh thu từ SQL Server (CinemaDB)
 * bằng các hàm tổng hợp SUM, COUNT, ISNULL, JOIN và GROUP BY (JV-10).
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

    /**
     * Tính tổng doanh thu trong khoảng [fromDate, toDate] (trả về 0 nếu chưa có vé).
     */
    public BigDecimal getTotalRevenue(LocalDate fromDate, LocalDate toDate) throws Exception {
        validateRange(fromDate, toDate);
        String sql = "SELECT ISNULL(SUM(t.Price), 0) AS TotalRevenue "
                + "FROM dbo.Tickets t "
                + "WHERE t.BookedAt >= ? AND t.BookedAt < ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(fromDate.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(toDate.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal val = rs.getBigDecimal("TotalRevenue");
                    return val != null ? val : BigDecimal.ZERO;
                }
            }
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal getTotalRevenue(Date from, Date to) throws Exception {
        return getTotalRevenue(toLocalDate(from), toLocalDate(to));
    }

    /**
     * Đếm tổng số vé đã bán trong khoảng [fromDate, toDate].
     */
    public int getTotalTickets(LocalDate fromDate, LocalDate toDate) throws Exception {
        validateRange(fromDate, toDate);
        String sql = "SELECT ISNULL(COUNT(t.TicketID), 0) AS TotalTickets "
                + "FROM dbo.Tickets t "
                + "WHERE t.BookedAt >= ? AND t.BookedAt < ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(fromDate.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(toDate.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("TotalTickets") : 0;
            }
        }
    }

    public int getTotalTickets(Date from, Date to) throws Exception {
        return getTotalTickets(toLocalDate(from), toLocalDate(to));
    }

    /**
     * Lấy tên phim có doanh thu cao nhất trong khoảng [fromDate, toDate],
     * trả về "Chưa có dữ liệu" nếu chưa phát sinh giao dịch vé.
     */
    public String getTopMovie(LocalDate fromDate, LocalDate toDate) throws Exception {
        validateRange(fromDate, toDate);
        String sql = "SELECT TOP 1 m.Title "
                + "FROM dbo.Tickets t "
                + "INNER JOIN dbo.Showtimes s ON t.ShowtimeID = s.ShowtimeID "
                + "INNER JOIN dbo.Movies m ON s.MovieID = m.MovieID "
                + "WHERE t.BookedAt >= ? AND t.BookedAt < ? "
                + "GROUP BY m.MovieID, m.Title "
                + "ORDER BY ISNULL(SUM(t.Price), 0) DESC, COUNT(t.TicketID) DESC, m.Title ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(fromDate.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(toDate.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getNString("Title");
                }
            }
        }
        return "Chưa có dữ liệu";
    }

    public String getTopMovie(Date from, Date to) throws Exception {
        return getTopMovie(toLocalDate(from), toLocalDate(to));
    }

    /**
     * Thống kê chi tiết số suất chiếu, số vé bán và doanh thu theo từng phim.
     */
    public List<MovieRevenueRow> getRevenueByMovie(LocalDate fromDate, LocalDate toDate) throws Exception {
        validateRange(fromDate, toDate);
        String sql = "SELECT m.MovieID, m.Title, "
                + "COUNT(DISTINCT s.ShowtimeID) AS ShowtimeCount, "
                + "COUNT(t.TicketID) AS TicketsSold, "
                + "ISNULL(SUM(t.Price), 0) AS DoanhThu "
                + "FROM dbo.Tickets t "
                + "INNER JOIN dbo.Showtimes s ON t.ShowtimeID = s.ShowtimeID "
                + "INNER JOIN dbo.Movies m ON s.MovieID = m.MovieID "
                + "WHERE t.BookedAt >= ? AND t.BookedAt < ? "
                + "GROUP BY m.MovieID, m.Title "
                + "ORDER BY DoanhThu DESC, TicketsSold DESC, m.Title ASC";

        List<MovieRevenueRow> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(fromDate.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(toDate.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new MovieRevenueRow(
                            rs.getInt("MovieID"),
                            rs.getNString("Title"),
                            rs.getInt("ShowtimeCount"),
                            rs.getInt("TicketsSold"),
                            rs.getBigDecimal("DoanhThu")
                    ));
                }
            }
        }
        return rows;
    }

    /**
     * Phiên bản trả về List<Object[]> {Title, ShowtimeCount, TicketsSold, DoanhThu}
     * nhận tham số java.sql.Date theo quy ước JV-10.
     */
    public List<Object[]> getRevenueByMovie(Date from, Date to) throws Exception {
        List<MovieRevenueRow> items = getRevenueByMovie(toLocalDate(from), toLocalDate(to));
        List<Object[]> result = new ArrayList<>(items.size());
        for (MovieRevenueRow row : items) {
            result.add(new Object[]{
                    row.getMovieTitle(),
                    row.getShowtimeCount(),
                    row.getTicketsSold(),
                    row.getTotalRevenue()
            });
        }
        return result;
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

    private static LocalDate toLocalDate(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("Ngày lọc không được null.");
        }
        return date.toLocalDate();
    }

    private static void validateRange(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null || toDate == null) {
            throw new IllegalArgumentException("Khoảng ngày thống kê không được để trống.");
        }
        if (fromDate.getYear() < 1900 || toDate.getYear() > 9998) {
            throw new IllegalArgumentException("Năm thống kê phải nằm trong khoảng 1900 đến 9998.");
        }
        if (fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("'Từ ngày' phải nhỏ hơn hoặc bằng 'Đến ngày'.");
        }
    }
}
