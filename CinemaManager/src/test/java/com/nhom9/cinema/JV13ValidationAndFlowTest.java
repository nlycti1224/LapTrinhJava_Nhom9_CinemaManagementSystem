package com.nhom9.cinema;

import com.nhom9.cinema.dao.MovieDAO;
import com.nhom9.cinema.dao.RoomDAO;
import com.nhom9.cinema.dao.ShowtimeDAO;
import com.nhom9.cinema.model.Movie;
import com.nhom9.cinema.model.Room;
import com.nhom9.cinema.model.Showtime;
import com.nhom9.cinema.ui.MovieManagementPanel;
import com.nhom9.cinema.ui.RoomManagementPanel;
import com.nhom9.cinema.ui.ShowtimeManagementPanel;
import com.nhom9.cinema.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Bộ kiểm thử tự động cho JV-13:
 * Kiểm thử toàn bộ luồng Quản lý Phim, Phòng chiếu và Suất chiếu
 * (bắt lỗi nhập trống, thời lượng/giá âm hoặc bằng 0, định dạng ngày/giờ,
 * trùng tên phòng, trùng lịch chiếu cùng phòng, ràng buộc khóa ngoại).
 */
public class JV13ValidationAndFlowTest {

    private static int passed = 0;

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void pass(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAIL: " + name);
        }
        passed++;
        System.out.println("[PASS] " + name);
    }

    private static void expectThrows(Class<? extends Throwable> expectedType, String name, ThrowingRunnable action) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (expectedType.isInstance(ex)) {
                passed++;
                System.out.println("[PASS] " + name + " -> " + ex.getMessage());
                return;
            }
            throw new AssertionError("FAIL: " + name + " (expected " + expectedType.getSimpleName()
                    + " but got " + ex.getClass().getSimpleName() + ": " + ex.getMessage() + ")", ex);
        }
        throw new AssertionError("FAIL: " + name + " (expected " + expectedType.getSimpleName() + " but nothing was thrown)");
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== JV-13: START VALIDATION & FLOW TESTS ===");
        testUiParsers();
        testMovieDao();
        testRoomDao();
        testShowtimeDao();
        System.out.println("=== ALL " + passed + " JV-13 TESTS PASSED ===");
    }

    private static void testUiParsers() {
        System.out.println("\n--- 1. UI Input Parsers & Validation ---");
        // Movie base price
        expectThrows(IllegalArgumentException.class, "Movie price empty",
                () -> MovieManagementPanel.parseBasePrice("   "));
        expectThrows(IllegalArgumentException.class, "Movie price negative",
                () -> MovieManagementPanel.parseBasePrice("-80000"));
        expectThrows(IllegalArgumentException.class, "Movie price zero",
                () -> MovieManagementPanel.parseBasePrice("0"));
        expectThrows(IllegalArgumentException.class, "Movie price non-numeric",
                () -> MovieManagementPanel.parseBasePrice("abc"));
        expectThrows(IllegalArgumentException.class, "Movie price mixed chars",
                () -> MovieManagementPanel.parseBasePrice("50abc"));
        expectThrows(IllegalArgumentException.class, "Movie price malformed grouping",
                () -> MovieManagementPanel.parseBasePrice("12.5.3"));
        expectThrows(IllegalArgumentException.class, "Movie price overflow",
                () -> MovieManagementPanel.parseBasePrice("100000000"));
        pass(new BigDecimal("85000").compareTo(MovieManagementPanel.parseBasePrice("85000")) == 0,
                "Movie price plain digits 85000");
        pass(new BigDecimal("85000").compareTo(MovieManagementPanel.parseBasePrice("85.000đ")) == 0,
                "Movie price formatted 85.000đ");

        // Movie duration
        expectThrows(IllegalArgumentException.class, "Movie duration empty",
                () -> MovieManagementPanel.parseDuration(""));
        expectThrows(IllegalArgumentException.class, "Movie duration negative",
                () -> MovieManagementPanel.parseDuration("-30"));
        expectThrows(IllegalArgumentException.class, "Movie duration zero",
                () -> MovieManagementPanel.parseDuration("0"));
        expectThrows(IllegalArgumentException.class, "Movie duration non-numeric",
                () -> MovieManagementPanel.parseDuration("hai gio"));
        expectThrows(IllegalArgumentException.class, "Movie duration > 600",
                () -> MovieManagementPanel.parseDuration("601"));
        pass(MovieManagementPanel.parseDuration("120") == 120, "Movie duration valid 120");

        // Room seat dimensions
        expectThrows(IllegalArgumentException.class, "Room rows empty",
                () -> RoomManagementPanel.parseSeatDimension("", "Số hàng ghế", 1, 20));
        expectThrows(IllegalArgumentException.class, "Room rows negative",
                () -> RoomManagementPanel.parseSeatDimension("-5", "Số hàng ghế", 1, 20));
        expectThrows(IllegalArgumentException.class, "Room rows zero",
                () -> RoomManagementPanel.parseSeatDimension("0", "Số hàng ghế", 1, 20));
        expectThrows(IllegalArgumentException.class, "Room rows non-numeric",
                () -> RoomManagementPanel.parseSeatDimension("xyz", "Số hàng ghế", 1, 20));
        expectThrows(IllegalArgumentException.class, "Room rows > max",
                () -> RoomManagementPanel.parseSeatDimension("25", "Số hàng ghế", 1, 20));
        pass(RoomManagementPanel.parseSeatDimension("8", "Số hàng ghế", 1, 20) == 8,
                "Room rows valid 8");
        expectThrows(IllegalArgumentException.class, "Room cols > max",
                () -> RoomManagementPanel.parseSeatDimension("30", "Số ghế/hàng", 1, 25));
        pass(RoomManagementPanel.parseSeatDimension("10", "Số ghế/hàng", 1, 25) == 10,
                "Room cols valid 10");

        // Showtime date/time strict validation
        expectThrows(IllegalArgumentException.class, "Showtime date empty",
                () -> ShowtimeManagementPanel.parseStartDateTime("", "18:30"));
        expectThrows(IllegalArgumentException.class, "Showtime time empty",
                () -> ShowtimeManagementPanel.parseStartDateTime("26/12/2026", ""));
        expectThrows(IllegalArgumentException.class, "Showtime invalid date 31/02/2026",
                () -> ShowtimeManagementPanel.parseStartDateTime("31/02/2026", "18:30"));
        expectThrows(IllegalArgumentException.class, "Showtime non-leap 29/02/2025",
                () -> ShowtimeManagementPanel.parseStartDateTime("29/02/2025", "18:30"));
        pass(ShowtimeManagementPanel.parseStartDateTime("29/02/2024", "18:30")
                .equals(LocalDateTime.of(2024, 2, 29, 18, 30)), "Showtime leap year 29/02/2024 valid");
        expectThrows(IllegalArgumentException.class, "Showtime invalid time 25:00",
                () -> ShowtimeManagementPanel.parseStartDateTime("26/12/2026", "25:00"));
        expectThrows(IllegalArgumentException.class, "Showtime invalid time 12:60",
                () -> ShowtimeManagementPanel.parseStartDateTime("26/12/2026", "12:60"));

        // Showtime ticket price
        expectThrows(IllegalArgumentException.class, "Showtime price empty",
                () -> ShowtimeManagementPanel.parseTicketPrice(" "));
        expectThrows(IllegalArgumentException.class, "Showtime price negative",
                () -> ShowtimeManagementPanel.parseTicketPrice("-50000"));
        expectThrows(IllegalArgumentException.class, "Showtime price zero",
                () -> ShowtimeManagementPanel.parseTicketPrice("0"));
        expectThrows(IllegalArgumentException.class, "Showtime price non-numeric",
                () -> ShowtimeManagementPanel.parseTicketPrice("abc"));
        expectThrows(IllegalArgumentException.class, "Showtime price overflow",
                () -> ShowtimeManagementPanel.parseTicketPrice("100000000"));
        pass(new BigDecimal("120000").compareTo(ShowtimeManagementPanel.parseTicketPrice("120.000đ")) == 0,
                "Showtime price valid 120.000đ");
    }

    private static void testMovieDao() throws Exception {
        System.out.println("\n--- 2. MovieDAO CRUD & Validation ---");
        MovieDAO movieDAO = new MovieDAO();

        List<Movie> initial = movieDAO.getAll();
        pass(initial.size() == 5, "MovieDAO.getAll() baseline == 5");
        pass(!movieDAO.search("Mai").isEmpty(), "MovieDAO.search('Mai') finds match");
        pass(movieDAO.search("KhongTonTai_JV13").isEmpty(), "MovieDAO.search non-existent returns empty");

        expectThrows(IllegalArgumentException.class, "MovieDAO.insert empty title",
                () -> movieDAO.insert(new Movie(0, "   ", "Hài", 100, new BigDecimal("80000"), "Đang chiếu")));
        expectThrows(IllegalArgumentException.class, "MovieDAO.insert empty genre",
                () -> movieDAO.insert(new Movie(0, "Test Genre", "", 100, new BigDecimal("80000"), "Đang chiếu")));
        expectThrows(IllegalArgumentException.class, "MovieDAO.insert negative duration",
                () -> movieDAO.insert(new Movie(0, "Test Dur", "Hài", -90, new BigDecimal("80000"), "Đang chiếu")));
        expectThrows(IllegalArgumentException.class, "MovieDAO.insert zero duration",
                () -> movieDAO.insert(new Movie(0, "Test Dur0", "Hài", 0, new BigDecimal("80000"), "Đang chiếu")));
        expectThrows(IllegalArgumentException.class, "MovieDAO.insert negative price",
                () -> movieDAO.insert(new Movie(0, "Test Price", "Hài", 100, new BigDecimal("-10000"), "Đang chiếu")));
        expectThrows(IllegalArgumentException.class, "MovieDAO.insert zero price",
                () -> movieDAO.insert(new Movie(0, "Test Price0", "Hài", 100, BigDecimal.ZERO, "Đang chiếu")));

        Movie m = new Movie(0, "  Phim Kiểm Thử JV13  ", "  Hành động  ", 100, new BigDecimal("85000"), "Đang chiếu");
        int movieId = movieDAO.insert(m);
        pass(movieId > 0, "MovieDAO.insert valid generated ID = " + movieId);
        pass("Phim Kiểm Thử JV13".equals(movieDAO.findById(movieId).getTitle()), "MovieDAO.insert trims title");

        m.setTitle("Phim Kiểm Thử JV13 (Đã sửa)");
        m.setDurationMin(110);
        pass(movieDAO.update(m), "MovieDAO.update valid");
        pass(movieDAO.findById(movieId).getDurationMin() == 110, "MovieDAO.update persisted duration");

        expectThrows(IllegalStateException.class, "MovieDAO.delete(1) blocked by linked showtimes",
                () -> movieDAO.delete(1));

        // Duration increase conflict check (tested with dedicated room & showtimes)
        RoomDAO roomDAO = new RoomDAO();
        ShowtimeDAO showtimeDAO = new ShowtimeDAO();
        Room tempRoom = new Room(0, "Phòng Test Duration JV13", 0);
        int tempRoomId = roomDAO.insertWithSeats(tempRoom, 3, 4);
        int s1Id = showtimeDAO.insert(new Showtime(0, movieId, tempRoomId,
                LocalDateTime.of(2027, 1, 10, 14, 0), new BigDecimal("80000")));
        int s2Id = showtimeDAO.insert(new Showtime(0, movieId, tempRoomId,
                LocalDateTime.of(2027, 1, 10, 16, 0), new BigDecimal("80000")));
        m.setDurationMin(150); // 14:00 + 150m = 16:30 overlaps 16:00!
        expectThrows(IllegalStateException.class, "MovieDAO.update rejects duration causing showtime overlap",
                () -> movieDAO.update(m));

        // Clean up
        pass(showtimeDAO.delete(s1Id), "Cleanup duration test showtime 1");
        pass(showtimeDAO.delete(s2Id), "Cleanup duration test showtime 2");
        pass(roomDAO.delete(tempRoomId), "Cleanup duration test room");
        pass(movieDAO.delete(movieId), "MovieDAO.delete unlinked movie OK");
    }

    private static void testRoomDao() throws Exception {
        System.out.println("\n--- 3. RoomDAO CRUD & Validation ---");
        RoomDAO roomDAO = new RoomDAO();

        pass(roomDAO.getAll().size() == 2, "RoomDAO.getAll() baseline == 2");
        pass(!roomDAO.search("Phòng chiếu 1").isEmpty(), "RoomDAO.search('Phòng chiếu 1') finds match");

        expectThrows(IllegalArgumentException.class, "RoomDAO.insertWithSeats empty name",
                () -> roomDAO.insertWithSeats(new Room(0, "   ", 0), 5, 5));
        expectThrows(IllegalStateException.class, "RoomDAO.insertWithSeats duplicate name (case-insensitive)",
                () -> roomDAO.insertWithSeats(new Room(0, "phòng chiếu 1", 0), 5, 5));
        expectThrows(IllegalArgumentException.class, "RoomDAO.insertWithSeats negative rows",
                () -> roomDAO.insertWithSeats(new Room(0, "Phòng Âm", 0), -2, 5));
        expectThrows(IllegalArgumentException.class, "RoomDAO.insertWithSeats zero cols",
                () -> roomDAO.insertWithSeats(new Room(0, "Phòng Không", 0), 5, 0));

        Room r = new Room(0, "Phòng Test JV13", 0);
        int roomId = roomDAO.insertWithSeats(r, 4, 5);
        pass(roomId > 0 && r.getTotalSeats() == 20, "RoomDAO.insertWithSeats(4,5) ID = " + roomId);
        pass(countSeats(roomId, null) == 20 && countSeats(roomId, "VIP") == 10,
                "RoomDAO.insertWithSeats generated 20 seats (10 VIP)");

        // Resize seats on unlinked room
        r.setRoomName("Phòng Test JV13 Resize");
        pass(roomDAO.updateWithSeats(r, 5, 6), "RoomDAO.updateWithSeats(5,6) OK");
        pass(countSeats(roomId, null) == 30 && countSeats(roomId, "VIP") == 12,
                "RoomDAO.updateWithSeats regenerated 30 seats (12 VIP)");

        // Rename room with linked showtimes allowed; resize blocked; duplicate blocked
        Room room1 = roomDAO.findById(1);
        String originalName = room1.getRoomName();
        expectThrows(IllegalStateException.class, "RoomDAO.updateWithSeats rejects duplicate name",
                () -> roomDAO.updateWithSeats(new Room(1, "Phòng chiếu 2", 25), 5, 5));
        expectThrows(IllegalStateException.class, "RoomDAO.updateWithSeats blocks resize when showtimes linked",
                () -> roomDAO.updateWithSeats(new Room(1, originalName, 30), 5, 6));
        room1.setRoomName("Phòng chiếu 1 Đổi tên");
        pass(roomDAO.updateWithSeats(room1, 5, 5), "RoomDAO.updateWithSeats allows rename without resize");
        room1.setRoomName(originalName);
        pass(roomDAO.updateWithSeats(room1, 5, 5), "RoomDAO.updateWithSeats restore original name");

        expectThrows(IllegalStateException.class, "RoomDAO.delete(1) blocked by linked showtimes",
                () -> roomDAO.delete(1));
        pass(roomDAO.delete(roomId), "RoomDAO.delete unlinked room OK");
        pass(countSeats(roomId, null) == 0, "RoomDAO.delete cleaned up seats");
    }

    private static void testShowtimeDao() throws Exception {
        System.out.println("\n--- 4. ShowtimeDAO CRUD, Search & Conflict Detection ---");
        MovieDAO movieDAO = new MovieDAO();
        RoomDAO roomDAO = new RoomDAO();
        ShowtimeDAO showtimeDAO = new ShowtimeDAO();

        List<Showtime> all = showtimeDAO.getAll();
        pass(all.size() == 6, "ShowtimeDAO.getAll() baseline == 6");
        pass(all.get(0).getMovieTitle() != null && all.get(0).getRoomName() != null,
                "ShowtimeDAO.getAll() populates movieTitle & roomName");
        pass(showtimeDAO.search(LocalDate.of(2025, 1, 15), null, 1, null).size() == 2,
                "ShowtimeDAO.search by date & room == 2");
        pass(!showtimeDAO.search(null, 1, null, "Đào").isEmpty(),
                "ShowtimeDAO.search by movieId & keyword");

        // Invalid input checks
        expectThrows(IllegalArgumentException.class, "ShowtimeDAO.insert null startTime",
                () -> showtimeDAO.insert(new Showtime(0, 1, 1, null, new BigDecimal("80000"))));
        expectThrows(IllegalArgumentException.class, "ShowtimeDAO.insert zero price",
                () -> showtimeDAO.insert(new Showtime(0, 1, 1, LocalDateTime.of(2027, 2, 1, 10, 0), BigDecimal.ZERO)));
        expectThrows(IllegalArgumentException.class, "ShowtimeDAO.insert negative price",
                () -> showtimeDAO.insert(new Showtime(0, 1, 1, LocalDateTime.of(2027, 2, 1, 10, 0), new BigDecimal("-50000"))));
        expectThrows(IllegalArgumentException.class, "ShowtimeDAO.insert non-existent room",
                () -> showtimeDAO.insert(new Showtime(0, 1, 9999, LocalDateTime.of(2027, 2, 1, 10, 0), new BigDecimal("80000"))));

        // Existing showtime 1: Movie 1 (120m) Room 1 at 2025-01-15 09:00-11:00
        Movie testMovie = new Movie(0, "Phim Lịch Chiếu JV13", "Kịch", 120, new BigDecimal("80000"), "Đang chiếu");
        int movieId = movieDAO.insert(testMovie);
        Room testRoom = new Room(0, "Phòng Lịch Chiếu JV13", 0);
        int roomId = roomDAO.insertWithSeats(testRoom, 4, 5);

        expectThrows(IllegalStateException.class, "Overlap exact match blocked",
                () -> showtimeDAO.insert(new Showtime(0, movieId, 1,
                        LocalDateTime.of(2025, 1, 15, 9, 0), new BigDecimal("80000"))));
        expectThrows(IllegalStateException.class, "Overlap partial start blocked (10:00)",
                () -> showtimeDAO.insert(new Showtime(0, movieId, 1,
                        LocalDateTime.of(2025, 1, 15, 10, 0), new BigDecimal("80000"))));
        expectThrows(IllegalStateException.class, "Overlap partial end blocked (08:00)",
                () -> showtimeDAO.insert(new Showtime(0, movieId, 1,
                        LocalDateTime.of(2025, 1, 15, 8, 0), new BigDecimal("80000"))));
        pass(!showtimeDAO.hasScheduleConflict(1, LocalDateTime.of(2025, 1, 15, 11, 0), movieId, null),
                "Back-to-back 11:00 allowed after 09:00-11:00");
        pass(!showtimeDAO.hasScheduleConflict(2, LocalDateTime.of(2025, 1, 15, 9, 0), movieId, null),
                "Same time 09:00 in different room allowed");

        // Cross-midnight overlap check in isolated room
        int late1 = showtimeDAO.insert(new Showtime(0, movieId, roomId,
                LocalDateTime.of(2027, 3, 1, 23, 0), new BigDecimal("95000"))); // 23:00 - 01:00
        expectThrows(IllegalStateException.class, "Cross-midnight overlap blocked (00:30 next day)",
                () -> showtimeDAO.insert(new Showtime(0, movieId, roomId,
                        LocalDateTime.of(2027, 3, 2, 0, 30), new BigDecimal("95000"))));
        int nextDayOk = showtimeDAO.insert(new Showtime(0, movieId, roomId,
                LocalDateTime.of(2027, 3, 2, 1, 0), new BigDecimal("95000"))); // 01:00 - 03:00

        // Update checks
        Showtime sLate1 = showtimeDAO.findById(late1);
        sLate1.setStartTime(LocalDateTime.of(2027, 3, 1, 22, 30)); // 22:30 - 00:30 (no conflict)
        pass(showtimeDAO.update(sLate1), "ShowtimeDAO.update self non-conflicting shift OK");

        sLate1.setStartTime(LocalDateTime.of(2027, 3, 1, 23, 30)); // 23:30 - 01:30 (overlaps nextDayOk)
        expectThrows(IllegalStateException.class, "ShowtimeDAO.update rejects overlap with another showtime",
                () -> showtimeDAO.update(sLate1));

        // Room change blocked on showtime with sold tickets (ID=1 is in Room 1)
        Showtime soldShowtime = showtimeDAO.findById(1);
        soldShowtime.setRoomId(roomId);
        expectThrows(IllegalStateException.class, "ShowtimeDAO.update rejects room change when tickets sold",
                () -> showtimeDAO.update(soldShowtime));

        expectThrows(IllegalStateException.class, "ShowtimeDAO.delete(1) blocked by sold tickets",
                () -> showtimeDAO.delete(1));

        // Clean up
        pass(showtimeDAO.delete(late1), "Cleanup showtime late1");
        pass(showtimeDAO.delete(nextDayOk), "Cleanup showtime nextDayOk");
        pass(roomDAO.delete(roomId), "Cleanup showtime test room");
        pass(movieDAO.delete(movieId), "Cleanup showtime test movie");
    }

    private static int countSeats(int roomId, String seatType) throws Exception {
        String sql = (seatType == null)
                ? "SELECT COUNT(*) FROM dbo.Seats WHERE RoomID = ?"
                : "SELECT COUNT(*) FROM dbo.Seats WHERE RoomID = ? AND SeatType = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            if (seatType != null) {
                ps.setNString(2, seatType);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
