package com.nhom9.cinema.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DBConnection {

    // ====== SỬA 2 DÒNG NÀY CHO KHỚP SQL MÁY BẠN ======
    private static final String USER = "sa";
    private static final String PASS = "123456";
    // =================================================

    private static final String SERVER  = "localhost";
    private static final String PORT    = "1433";
    private static final String DB_NAME = "CinemaDB";

    private static final String URL =
            "jdbc:sqlserver://" + SERVER + ":" + PORT
            + ";databaseName=" + DB_NAME
            + ";encrypt=true;trustServerCertificate=true";

    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Không tìm thấy driver SQL Server JDBC.");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) AS Total FROM dbo.Movies")) {

            System.out.println("✅ Kết nối SQL Server thành công!");
            if (rs.next()) {
                System.out.println("🎬 Tổng số phim hiện có trong bảng Movies: " + rs.getInt("Total"));
            }

        } catch (Exception e) {
            System.err.println("❌ Kết nối thất bại: " + e.getMessage());
            e.printStackTrace();
        }
    }
}