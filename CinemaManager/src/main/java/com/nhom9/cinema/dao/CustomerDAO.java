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
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean existsByPhone(String phone, Integer excludeCustomerId) throws Exception {
        String sql = (excludeCustomerId == null)
                ? "SELECT COUNT(1) FROM dbo.Customers WHERE Phone = ?"
                : "SELECT COUNT(1) FROM dbo.Customers WHERE Phone = ? AND CustomerID <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            if (excludeCustomerId != null) {
                ps.setInt(2, excludeCustomerId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public Customer insert(Customer customer) throws Exception {
        String sql = "INSERT INTO dbo.Customers (FullName, Phone, Points) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhone());
            ps.setInt(3, customer.getPoints());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    customer.setCustomerId(keys.getInt(1));
                }
            }
        }
        return customer;
    }

    public boolean update(Customer customer) throws Exception {
        String sql = "UPDATE dbo.Customers SET FullName = ?, Phone = ?, Points = ? WHERE CustomerID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhone());
            ps.setInt(3, customer.getPoints());
            ps.setInt(4, customer.getCustomerId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int customerId) throws Exception {
        String sql = "DELETE FROM dbo.Customers WHERE CustomerID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("CustomerID"),
                rs.getString("FullName"),
                rs.getString("Phone"),
                rs.getInt("Points")
        );
    }
}
