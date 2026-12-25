package com.nhom9.cinema.dao;

import com.nhom9.cinema.model.Customer;
import com.nhom9.cinema.model.Seat;
import com.nhom9.cinema.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

/**
 * DAO xử lý đặt vé và lưu giao dịch bán vé vào SQL Server (dbo.Tickets, dbo.Customers).
 */
public class TicketDAO {

    private static final int POINTS_PER_TICKET = 10;

    /**
     * Tìm khách hàng thành viên theo số điện thoại.
     * Trả về null nếu không tìm thấy.
     */
    public Customer findCustomerByPhone(String phone) throws Exception {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT CustomerID, FullName, Phone, Points FROM dbo.Customers WHERE Phone = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, phone.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                            rs.getInt("CustomerID"),
                            rs.getNString("FullName"),
                            rs.getNString("Phone"),
                            rs.getInt("Points")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Lưu toàn bộ danh sách vé đã chọn vào bảng dbo.Tickets trong một Transaction an toàn.
     * Nếu có customerId, cộng thêm 10 điểm/vé vào bảng dbo.Customers.
     *
     * @param showtimeId    ID suất chiếu
     * @param selectedSeats Danh sách ghế đang chọn
     * @param customerId    ID khách hàng (null nếu là khách lẻ)
     * @param userId        ID nhân viên/admin thực hiện bán vé
     * @param unitPrice     Giá vé cơ bản của suất chiếu (chưa gồm ExtraPrice của ghế)
     * @return true nếu lưu thành công toàn bộ vé
     */
    public boolean bookTickets(int showtimeId, List<Seat> selectedSeats, Integer customerId,
                               int userId, double unitPrice) throws Exception {
        if (selectedSeats == null || selectedSeats.isEmpty()) {
            throw new IllegalArgumentException("Danh sách ghế đặt không được rỗng.");
        }

        String insertTicketSql =
                "INSERT INTO dbo.Tickets (ShowtimeID, SeatID, CustomerID, UserID, Price) VALUES (?, ?, ?, ?, ?)";
        String addPointsSql =
                "UPDATE dbo.Customers SET Points = Points + ? WHERE CustomerID = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            BigDecimal basePrice = BigDecimal.valueOf(unitPrice);
            try (PreparedStatement ps = conn.prepareStatement(insertTicketSql)) {
                for (Seat seat : selectedSeats) {
                    BigDecimal extra = (seat.getExtraPrice() != null) ? seat.getExtraPrice() : BigDecimal.ZERO;
                    BigDecimal finalPrice = basePrice.add(extra);

                    ps.setInt(1, showtimeId);
                    ps.setInt(2, seat.getSeatId());
                    if (customerId != null) {
                        ps.setInt(3, customerId);
                    } else {
                        ps.setNull(3, Types.INTEGER);
                    }
                    ps.setInt(4, userId);
                    ps.setBigDecimal(5, finalPrice);
                    ps.executeUpdate();
                }
            }

            if (customerId != null) {
                int earnedPoints = selectedSeats.size() * POINTS_PER_TICKET;
                try (PreparedStatement psPoints = conn.prepareStatement(addPointsSql)) {
                    psPoints.setInt(1, earnedPoints);
                    psPoints.setInt(2, customerId);
                    psPoints.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            if (ex.getErrorCode() == 2627 || ex.getErrorCode() == 2601) {
                throw new IllegalStateException(
                        "Một hoặc nhiều ghế bạn chọn đã có người mua trước đó. Hệ thống sẽ tải lại sơ đồ ghế!", ex);
            }
            throw ex;
        } catch (Exception ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
