# Hệ thống Quản lý Rạp chiếu phim (CinemaManager) — Java Nhóm 9

Ứng dụng desktop Java Swing (Maven + NetBeans) sử dụng giao diện **FlatLaf** (`ThemeConfig`) và kết nối **Microsoft SQL Server (JDBC)** theo kiến trúc **MVC / DAO**.

## 1. Các phân hệ đã hoàn thiện (6/6)

| Phân hệ | Giao diện (`ui/`) | Nghiệp vụ (`dao/`) |
|---|---|---|
| Đăng nhập & Phân quyền RBAC | `LoginFrame.java`, `MainFrame.java` | `UserDAO` |
| Quản lý Phim | `MovieManagementPanel.java` | `MovieDAO` |
| Quản lý Phòng chiếu & Ghế | `RoomManagementPanel.java` | `RoomDAO`, `SeatDAO` |
| Quản lý Suất chiếu | `ShowtimeManagementPanel.java` | `ShowtimeDAO` |
| Bán vé & Sơ đồ chọn ghế | `TicketBookingPanel.java` | `TicketDAO`, `SeatDAO` |
| Khách hàng & Thống kê doanh thu | `CustomerPanel.java`, `ReportPanel.java` | `CustomerDAO`, `ReportDAO` |

## 2. Khởi tạo CSDL SQL Server (`CinemaDB`)

- Chạy **1 file duy nhất**: `database/cinema_full_final.sql` trong SSMS hoặc `sqlcmd` (chi tiết xem thêm tại `README_SQL.md`).
- Dữ liệu mẫu: `2` tài khoản, `8` phim, `3` phòng chiếu, `75` ghế, `10` suất chiếu, `10` khách hàng, `15` vé đã bán.

Tài khoản đăng nhập mặc định:
- **Admin:** `admin` / `123456` *(toàn quyền cả 6 phân hệ)*
- **Nhân viên bán vé (Staff):** `staff` / `123456` *(chỉ mở Bán vé & Ghế, Khách hàng)*

## 3. Cấu hình kết nối & Chạy ứng dụng

1. Bật **TCP/IP** cổng `1433` trong *SQL Server Configuration Manager* và khởi động lại dịch vụ SQL Server.
2. Kiểm tra `USER` / `PASS` (mặc định `sa` / `123456`) trong `CinemaManager/src/main/java/com/nhom9/cinema/util/DBConnection.java`.
3. Mở thư mục `CinemaManager` bằng **Apache NetBeans** (**JDK 17+**) → chuột phải project → **Clean and Build** → **Run** (tự khởi chạy từ `com.nhom9.cinema.ui.LoginFrame`).
4. Hoặc chạy bằng dòng lệnh Maven trong `CinemaManager/`:
   ```bash
   mvn compile exec:java
   ```

## 4. Kiểm thử tự động & Báo cáo

- `CinemaManager/src/test/java/com/nhom9/cinema/JV13ValidationAndFlowTest.java` — Validation & luồng nghiệp vụ Phim, Phòng, Suất chiếu (xem `docs/jv-13/test-report.md`).
- `CinemaManager/src/test/java/com/nhom9/cinema/JV15CustomerAndReportTest.java` — Validation SĐT, ngày tháng & đối chiếu doanh thu (xem `docs/jv-15/test-report.md`).
- Minh chứng giao diện: `CinemaManager/screenshots/` và `docs/jv-05/`.
