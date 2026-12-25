package com.nhom9.cinema.dao;

import com.nhom9.cinema.model.User;
import com.nhom9.cinema.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác với bảng dbo.Users trong CinemaDB (Quest JV-07).
 * Dùng PreparedStatement để tránh lỗi ký tự đặc biệt và chống SQL Injection.
 */
public class UserDAO {

    /**
     * Xác thực đăng nhập bằng tên đăng nhập và mật khẩu.
     *
     * @return User hợp lệ hoặc null nếu sai tài khoản/mật khẩu
     */
    public User authenticate(String username, String password) throws Exception {
        String sql = "SELECT UserID, Username, Password, FullName, Role "
                   + "FROM dbo.Users WHERE Username = ? AND Password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username == null ? "" : username.trim());
            ps.setString(2, password == null ? "" : password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Tìm tài khoản theo username.
     */
    public User findByUsername(String username) throws Exception {
        String sql = "SELECT UserID, Username, Password, FullName, Role "
                   + "FROM dbo.Users WHERE Username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username == null ? "" : username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Lấy toàn bộ danh sách tài khoản trong hệ thống.
     */
    public List<User> getAll() throws Exception {
        List<User> list = new ArrayList<>();
        String sql = "SELECT UserID, Username, Password, FullName, Role "
                   + "FROM dbo.Users ORDER BY UserID";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private User mapRow(ResultSet rs) throws Exception {
        return new User(
                rs.getInt("UserID"),
                rs.getString("Username"),
                rs.getString("Password"),
                rs.getString("FullName"),
                rs.getString("Role")
        );
    }
}
