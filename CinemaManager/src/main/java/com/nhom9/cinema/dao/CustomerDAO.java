package com.nhom9.cinema.dao;

import com.nhom9.cinema.model.Customer;
import com.nhom9.cinema.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác với bảng dbo.Customers trên SQL Server (CinemaDB).
 * Hỗ trợ CRUD, tìm kiếm theo từ khóa/SĐT và cộng điểm tích lũy (JV-10).
 */
public class CustomerDAO {

    public List<Customer> getAll() throws Exception {
        String sql = "SELECT CustomerID, FullName, Phone, Points FROM dbo.Customers ORDER BY CustomerID";
        List<Customer> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Customer> search(String keyword) throws Exception {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        String sql = "SELECT CustomerID, FullName, Phone, Points FROM dbo.Customers "
                + "WHERE FullName LIKE ? OR Phone LIKE ? ORDER BY CustomerID";
        String pattern = "%" + keyword.trim() + "%";
        List<Customer> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Tìm khách hàng thành viên theo số điện thoại chính xác.
     * Trả về null nếu không tìm thấy.
     */
    public Customer findByPhone(String phone) throws Exception {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT CustomerID, FullName, Phone, Points FROM dbo.Customers WHERE Phone = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, phone.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByPhone(String phone, Integer excludeCustomerId) throws Exception {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        String sql = (excludeCustomerId == null)
                ? "SELECT COUNT(1) FROM dbo.Customers WHERE Phone = ?"
                : "SELECT COUNT(1) FROM dbo.Customers WHERE Phone = ? AND CustomerID <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, phone.trim());
            if (excludeCustomerId != null) {
                ps.setInt(2, excludeCustomerId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public Customer insert(Customer customer) throws Exception {
        validateCustomer(customer);
        String sql = "INSERT INTO dbo.Customers (FullName, Phone, Points) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setNString(1, customer.getFullName().trim());
            ps.setNString(2, customer.getPhone().trim());
            ps.setInt(3, customer.getPoints());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    customer.setCustomerId(keys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2627 || ex.getErrorCode() == 2601) {
                throw new IllegalStateException("Số điện thoại này đã tồn tại trong hệ thống.", ex);
            }
            throw ex;
        }
        return customer;
    }

    public boolean update(Customer customer) throws Exception {
        validateCustomer(customer);
        if (customer.getCustomerId() <= 0) {
            throw new IllegalArgumentException("Mã khách hàng không hợp lệ.");
        }
        String sql = "UPDATE dbo.Customers SET FullName = ?, Phone = ?, Points = ? WHERE CustomerID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, customer.getFullName().trim());
            ps.setNString(2, customer.getPhone().trim());
            ps.setInt(3, customer.getPoints());
            ps.setInt(4, customer.getCustomerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2627 || ex.getErrorCode() == 2601) {
                throw new IllegalStateException("Số điện thoại này đang thuộc về khách hàng khác.", ex);
            }
            throw ex;
        }
    }

    public boolean delete(int customerId) throws Exception {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Mã khách hàng không hợp lệ.");
        }
        String sql = "DELETE FROM dbo.Customers WHERE CustomerID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cộng thêm điểm tích lũy cho khách hàng thành viên.
     */
    public boolean addPoints(int customerId, int points) throws Exception {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Mã khách hàng không hợp lệ.");
        }
        if (points < 0) {
            throw new IllegalArgumentException("Số điểm cộng thêm không được âm.");
        }
        String sql = "UPDATE dbo.Customers SET Points = Points + ? WHERE CustomerID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, points);
            ps.setInt(2, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    private void validateCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Thông tin khách hàng không được rỗng.");
        }
        if (customer.getFullName() == null || customer.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Họ tên khách hàng không được để trống.");
        }
        if (customer.getFullName().trim().length() > 100) {
            throw new IllegalArgumentException("Họ tên khách hàng không được vượt quá 100 ký tự.");
        }
        if (customer.getPhone() == null || !customer.getPhone().trim().matches("0\\d{9}")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm đúng 10 chữ số (0-9) và bắt đầu bằng số 0.");
        }
        if (customer.getPoints() < 0) {
            throw new IllegalArgumentException("Điểm tích lũy không được âm.");
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("CustomerID"),
                rs.getNString("FullName"),
                rs.getNString("Phone"),
                rs.getInt("Points")
        );
    }
}
