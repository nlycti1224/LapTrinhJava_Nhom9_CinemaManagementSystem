package com.nhom9.cinema;

import com.nhom9.cinema.dao.CustomerDAO;
import com.nhom9.cinema.dao.ReportDAO;
import com.nhom9.cinema.model.Customer;
import com.nhom9.cinema.ui.CustomerPanel;
import com.nhom9.cinema.ui.ReportPanel;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;

/**
 * Bộ kiểm thử tự động cho JV-15:
 * Kiểm thử chặt chẽ validation SĐT (đúng 10 chữ số 0-9), họ tên, điểm tích lũy,
 * định dạng ngày yyyy-MM-dd, khoảng ngày Từ ngày <= Đến ngày, định dạng tiền tệ
 * và validation tầng DAO cho CustomerDAO / ReportDAO.
 */
public class JV15CustomerAndReportTest {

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
        System.out.println("=== JV-15: START CUSTOMER & REPORT VALIDATION TESTS ===");
        testCustomerUiValidation();
        testReportUiValidation();
        testDaoValidation();
        System.out.println("=== ALL " + passed + " JV-15 TESTS PASSED ===");
    }

    private static void testCustomerUiValidation() {
        System.out.println("\n--- 1. CustomerPanel Validation ---");
        expectThrows(IllegalArgumentException.class, "Customer name empty",
                () -> CustomerPanel.validateFullName("   "));
        expectThrows(IllegalArgumentException.class, "Customer name > 100 chars",
                () -> CustomerPanel.validateFullName("A".repeat(101)));
        pass("Nguyễn Văn An".equals(CustomerPanel.validateFullName("  Nguyễn Văn An  ")),
                "Customer name trimmed valid");

        expectThrows(IllegalArgumentException.class, "Phone empty",
                () -> CustomerPanel.validatePhone(""));
        expectThrows(IllegalArgumentException.class, "Phone contains letters",
                () -> CustomerPanel.validatePhone("09012abc67"));
        expectThrows(IllegalArgumentException.class, "Phone 9 digits (too short)",
                () -> CustomerPanel.validatePhone("090123456"));
        expectThrows(IllegalArgumentException.class, "Phone 11 digits (too long)",
                () -> CustomerPanel.validatePhone("09012345678"));
        expectThrows(IllegalArgumentException.class, "Phone not starting with 0",
                () -> CustomerPanel.validatePhone("1901234567"));
        pass("0901234567".equals(CustomerPanel.validatePhone(" 0901234567 ")),
                "Phone valid 10 digits");

        expectThrows(IllegalArgumentException.class, "Points negative",
                () -> CustomerPanel.parsePoints("-10"));
        expectThrows(IllegalArgumentException.class, "Points non-numeric",
                () -> CustomerPanel.parsePoints("abc"));
        pass(CustomerPanel.parsePoints("") == 0, "Points empty defaults to 0");
        pass(CustomerPanel.parsePoints("250") == 250, "Points valid 250");
    }

    private static void testReportUiValidation() {
        System.out.println("\n--- 2. ReportPanel Date & Currency Validation ---");
        expectThrows(IllegalArgumentException.class, "Date empty",
                () -> ReportPanel.parseStrictDate("  ", "Ngày bắt đầu"));
        expectThrows(IllegalArgumentException.class, "Date wrong format 32/13/2026",
                () -> ReportPanel.parseStrictDate("32/13/2026", "Ngày bắt đầu"));
        expectThrows(IllegalArgumentException.class, "Date invalid calendar 2026-02-30",
                () -> ReportPanel.parseStrictDate("2026-02-30", "Ngày bắt đầu"));
        expectThrows(IllegalArgumentException.class, "Date missing leading zero 2025-1-14",
                () -> ReportPanel.parseStrictDate("2025-1-14", "Ngày bắt đầu"));
        expectThrows(IllegalArgumentException.class, "Date year out of SQL range 9999",
                () -> ReportPanel.parseStrictDate("9999-12-31", "Ngày kết thúc"));
        pass(LocalDate.of(2025, 1, 14).equals(ReportPanel.parseStrictDate("2025-01-14", "Ngày bắt đầu")),
                "Date valid 2025-01-14");

        expectThrows(IllegalArgumentException.class, "Date range from > to",
                () -> ReportPanel.validateDateRange(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1)));
        ReportPanel.validateDateRange(LocalDate.of(2025, 1, 14), LocalDate.of(2025, 1, 14));
        pass(true, "Date range same day valid");

        pass("415.000 đ".equals(ReportPanel.formatCurrency(new BigDecimal("415000.00"))),
                "Currency format 415.000 đ exact");
        pass("0 đ".equals(ReportPanel.formatCurrency(null)),
                "Currency format null -> 0 đ");
    }

    private static void testDaoValidation() {
        System.out.println("\n--- 3. CustomerDAO & ReportDAO Guards ---");
        CustomerDAO cdao = new CustomerDAO();
        expectThrows(IllegalArgumentException.class, "CustomerDAO rejects 11-digit phone",
                () -> cdao.insert(new Customer(0, "Test", "09012345678", 10)));
        expectThrows(IllegalArgumentException.class, "CustomerDAO rejects alpha phone",
                () -> cdao.insert(new Customer(0, "Test", "09012abcd7", 10)));
        expectThrows(IllegalArgumentException.class, "CustomerDAO rejects negative addPoints",
                () -> cdao.addPoints(1, -5));

        ReportDAO rdao = new ReportDAO();
        expectThrows(IllegalArgumentException.class, "ReportDAO rejects year > 9998",
                () -> rdao.getTotalRevenue(LocalDate.of(2025, 1, 1), LocalDate.of(9999, 12, 31)));
        expectThrows(IllegalArgumentException.class, "ReportDAO rejects from > to",
                () -> rdao.getRevenueByMovie(Date.valueOf("2025-02-01"), Date.valueOf("2025-01-01")));
    }
}
