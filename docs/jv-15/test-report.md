# Báo cáo kiểm thử JV-15 — Khách hàng & Đối chiếu số liệu Thống kê

- **Nhiệm vụ:** Kiểm thử toàn bộ màn hình Quản lý Khách hàng (`CustomerPanel`), Thống kê Doanh thu (`ReportPanel`), kiểm tra validation SĐT / ngày tháng / trùng SĐT (`UNIQUE`), và đối chiếu khớp số liệu tuyệt đối với `Tickets` & `Customers` trên SQL Server (`CinemaDB`).
- **Thực hiện:** Nguyễn Đức Tuấn
- **Môi trường:** Java 17, FlatLaf (`ThemeConfig`), Microsoft SQL Server (`CinemaDB`), `mssql-jdbc` 12.8.1.
- **Bộ kiểm thử tự động:** `CinemaManager/src/test/java/com/nhom9/cinema/JV15CustomerAndReportTest.java`
- **Kết quả chạy:** **28 / 28 PASS** (`JV15CustomerAndReportTest`) + đối chiếu trực tiếp SQL Server (`CinemaDB`).

## 1. Các lỗi đã phát hiện & vá trong JV-15

| # | Phân hệ | Vấn đề phát hiện trước khi sửa | Cách sửa |
|---|---------|-------------------------------|----------|
| 1 | `CustomerPanel` | Regex `0\d{9,10}` cho phép nhập 11 chữ số; chưa chặn họ tên dài > 100 ký tự (`NVARCHAR(100)`); ngoại lệ `SQLException` mã `2627`/`2601` (`UNIQUE` SĐT) khi thêm/sửa chưa được tách thành cảnh báo thân thiện. | Tách helper `validateFullName()`, `validatePhone()` (`0\d{9}` — đúng 10 chữ số `0-9`), `parsePoints()`; bắt `SQLException` mã `2627`/`2601` hiển thị `JOptionPane.WARNING_MESSAGE` tiếng Việt rõ ràng. |
| 2 | `CustomerDAO` | `validateCustomer()` chưa siết đúng 10 chữ số SĐT và độ dài tối đa 100 ký tự; chưa chuyển mã lỗi SQL `2627`/`2601` thành `IllegalStateException`. | Siết regex `0\d{9}` và `length <= 100` ở `validateCustomer()`; chuyển lỗi `UNIQUE` thành `IllegalStateException` thân thiện. |
| 3 | `ReportPanel` | Dùng `LocalDate.parse()` mặc định và `longValue()` để định dạng tiền tệ (có nguy cơ làm tròn nếu có phần lẻ thập phân). | Thêm `parseStrictDate()` dùng `DateTimeFormatter("uuuu-MM-dd")` với `ResolverStyle.STRICT`, chặn năm ngoài `1900..9998`, tách `validateDateRange()` (`Từ ngày <= Đến ngày`), đổi `formatCurrency(BigDecimal)` giữ nguyên độ chính xác `DECIMAL(10,2)`. |
| 4 | `ReportDAO` | `validateRange()` chưa chặn năm > `9998` (khi gọi `toDate.plusDays(1)` sẽ vượt trần `DATETIME` `9999-12-31` của SQL Server). | Bổ sung kiểm tra `fromDate.getYear() < 1900 || toDate.getYear() > 9998` trong `validateRange()`. |

## 2. Kết quả kiểm thử tự động (`28/28 PASS`)

1. **`CustomerPanel` Validation (13 test):** Tên rỗng, tên > 100 ký tự, trim tên hợp lệ; SĐT rỗng, chứa chữ (`09012abc67`), 9 chữ số, 11 chữ số, không bắt đầu bằng `0`, SĐT 10 số hợp lệ (`0901234567`); điểm âm, chữ cái, rỗng mặc định `0`, điểm hợp lệ `250`.
2. **`ReportPanel` Date & Currency Validation (10 test):** Ngày rỗng, sai định dạng (`32/13/2026`), ngày không có thật (`2026-02-30`), thiếu số `0` đầu (`2025-1-14`), năm `9999`, ngày hợp lệ (`2025-01-14`), khoảng `Từ ngày > Đến ngày`, cùng ngày hợp lệ; định dạng tiền tệ `415.000 đ` và `null -> 0 đ`.
3. **`CustomerDAO` & `ReportDAO` Guards (5 test):** Từ chối SĐT 11 số/chứa chữ, từ chối `addPoints` âm, từ chối năm `> 9998` và khoảng ngày đảo ngược.

## 3. Kết quả đối chiếu số liệu trên `CinemaDB` (`sqlcmd`)

| Mốc kiểm tra | Khách `0901234567` | Tổng số vé (`Tickets`) | Tổng doanh thu (`SUM(Price)`) | Doanh thu *Đào, Phở và Piano* |
|---|---:|---:|---:|---:|
| Ban đầu (seed) | `10` điểm | `5` vé | `415.000 đ` (`415000.00`) | `3` vé / `240.000 đ` |
| Sau bán thêm 2 vé (`80.000đ` x 2 = `160.000đ`) | `30` điểm (`+20`) | `7` vé (`+2`) | `575.000 đ` (`+160.000 đ`) | `5` vé / `400.000 đ` |
| Sau hoàn tác giao dịch test (`ROLLBACK`) | `10` điểm | `5` vé | `415.000 đ` | `3` vé / `240.000 đ` |
