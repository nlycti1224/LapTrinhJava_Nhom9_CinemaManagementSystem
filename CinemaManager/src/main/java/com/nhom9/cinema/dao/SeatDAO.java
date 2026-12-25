package com.nhom9.cinema.dao;

import com.nhom9.cinema.model.Seat;
import com.nhom9.cinema.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DAO thao tác dữ liệu ghế ngồi (dbo.Seats) và trạng thái ghế đã bán theo suất chiếu (dbo.Tickets).
 */
public class SeatDAO {

    /**
     * Lấy toàn bộ danh sách ghế của một phòng chiếu, sắp xếp theo hàng (A..E) và số ghế (1..5).
     */
    public List<Seat> getSeatsByRoom(int roomId) throws Exception {
        String sql = "SELECT SeatID, RoomID, SeatCode, SeatType, ExtraPrice "
                + "FROM dbo.Seats "
                + "WHERE RoomID = ? "
                + "ORDER BY LEFT(SeatCode, 1), TRY_CAST(SUBSTRING(SeatCode, 2, 10) AS INT), SeatCode";

        List<Seat> seats = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Seat seat = new Seat(
                            rs.getInt("SeatID"),
                            rs.getInt("RoomID"),
                            rs.getNString("SeatCode"),
                            rs.getNString("SeatType"),
                            rs.getBigDecimal("ExtraPrice")
                    );
                    seats.add(seat);
                }
            }
        }
        return seats;
    }

    /**
     * Lấy tập hợp SeatID đã được bán trong bảng Tickets cho một suất chiếu cụ thể.
     */
    public Set<Integer> getBookedSeatIds(int showtimeId) throws Exception {
        String sql = "SELECT SeatID FROM dbo.Tickets WHERE ShowtimeID = ?";
        Set<Integer> bookedIds = new HashSet<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, showtimeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookedIds.add(rs.getInt("SeatID"));
                }
            }
        }
        return bookedIds;
    }
}
