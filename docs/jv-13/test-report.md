# Báo cáo kiểm thử JV-13 — Quản lý Phim / Phòng chiếu / Suất chiếu

- **Nhiệm vụ:** Kiểm thử toàn bộ luồng Quản lý Phim / Phòng / Suất chiếu (bắt lỗi nhập trống, thời lượng/giá âm, trùng lịch chiếu) và sửa sạch lỗi trước khi demo.
- **Thực hiện:** Triệu Khắc Nguyên
- **Môi trường:** Java 17, Maven, Apache NetBeans, FlatLaf (`ThemeConfig`), Microsoft SQL Server (`CinemaDB`).
- **Bộ kiểm thử tự động:** `CinemaManager/src/test/java/com/nhom9/cinema/JV13ValidationAndFlowTest.java`
- **Kết quả chạy:** **94 / 94 PASS** (xác nhận trên SQL Server thật, `CinemaDB` đã re-seed sạch sau kiểm thử).

## 1. Các lỗi đã phát hiện & sửa

| # | Phân hệ | Lỗi phát hiện trước khi sửa | Cách sửa |
|---|---------|----------------------------|----------|
| 1 | `MovieDAO` | Chưa kiểm tra dữ liệu rỗng, độ dài cột, thời lượng âm/`= 0`, giá cơ bản âm/`= 0` ở tầng DAO; sửa `DurationMin` có thể làm các suất chiếu đã lên lịch trong cùng phòng bị chồng giờ. | Thêm `validateMovie()` (rỗng, quá độ dài, `DurationMin` 1–600, `BasePrice` 1–99.999.999, trim chuỗi); thêm truy vấn kiểm tra xung đột lịch khi cập nhật `DurationMin`. |
| 2 | `MovieManagementPanel` | `parsePrice` tự cắt ký tự không phải số (`50abc` → `50`, `-80000` → `80000`, `""` → mặc định `80000`); `JSpinner` âm thầm hoàn giá trị cũ khi gõ số âm/`0`/chữ; `cboTheLoai` có thể để trống khi sửa; sắp xếp cột ID theo chuỗi. | Thêm `parseBasePrice()` & `parseDuration()` nghiêm ngặt; đọc trực tiếp text từ `JSpinner.DefaultEditor`; bắt lỗi thể loại trống; thêm placeholder FlatLaf, comparator sắp xếp ID theo số và dùng `ThemeConfig.apply()`. |
| 3 | `RoomDAO` | Cho phép tạo phòng trùng tên (không phân biệt hoa/thường), không chặn `totalSeats <= 0`, không cập nhật/sinh lại ghế khi đổi kích thước phòng, chưa kiểm tra vé liên kết khi xóa/đổi ghế. | Thêm `validateRoomName()`, `validateSeatGrid()`, `ensureUniqueRoomName()`; bổ sung `updateWithSeats()` (cho đổi tên khi đã có suất chiếu, chặn đổi số ghế nếu có suất chiếu/vé, tự sinh lại ghế trong transaction nếu phòng trống); kiểm tra cả `Showtimes` và `Tickets` khi xóa. |
| 4 | `RoomManagementPanel` | Gõ số âm/`0`/chữ vào spinner số hàng/số ghế không hiện cảnh báo; nút Cập nhật chưa gọi `updateWithSeats()`; chưa hiển thị lỗi `IllegalArgumentException`/`IllegalStateException` rõ ràng. | Thêm `parseSeatDimension()`, đọc text trực tiếp từ spinner, gọi `roomDAO.updateWithSeats()`, bắt cảnh báo `WARNING_MESSAGE`, thêm placeholder và comparator ID theo số. |
| 5 | `ShowtimeDAO` | Chưa kiểm tra `startTime == null`, giá vé âm/`= 0`, phòng không tồn tại; thông báo trùng lịch chưa nêu rõ suất bị trùng; cho phép đổi phòng của suất chiếu đã bán vé. | Thêm `validateShowtime()`, `ensureRoomExists()`, `findConflictDetail()` (trả về mã suất, tên phim, khung giờ và ngày bị trùng); chặn đổi phòng khi suất đã có vé bán. |
| 6 | `ShowtimeManagementPanel` | `DateTimeFormatter` mặc định chấp nhận ngày không tồn tại (vd: `31/02/2026`); spinner giá vé bị kẹp khoảng `30.000–500.000` và không bắt nhập âm/chữ; `cboTrangThai` cho chỉnh dù trạng thái được tính tự động; `refresh` gọi thẳng `btnLocActionPerformed(null)` có thể popup lỗi khi ô lọc ngày đang nhập dở. | Chuyển sang `ResolverStyle.STRICT` (`dd/MM/uuuu`, `HH:mm`); mở rộng model `spnGiaVe` (`0–99.999.999`) và thêm `parseTicketPrice()` kiểm tra trực tiếp text spinner; khóa `cboTrangThai` kèm tooltip; thay bằng `refreshCurrentView()` an toàn; thêm placeholder và comparator ID theo số. |

## 2. Danh sách nhóm test đã chạy (`94/94 PASS`)

1. **UI Input Parsers & Validation (36 test):**
   - `MovieManagementPanel.parseBasePrice` & `parseDuration`: trống, âm, `= 0`, chữ, trộn ký tự (`50abc`), sai định dạng dấu phân cách (`12.5.3`), vượt giới hạn, giá hợp lệ (`85000`, `85.000đ`, `120`).
   - `RoomManagementPanel.parseSeatDimension`: trống, âm, `= 0`, chữ, vượt trần số hàng/số ghế, giá trị hợp lệ.
   - `ShowtimeManagementPanel.parseStartDateTime` & `parseTicketPrice`: trống ngày/giờ, ngày không tồn tại (`31/02/2026`, `29/02/2025`), năm nhuận hợp lệ (`29/02/2024`), giờ không hợp lệ (`25:00`, `12:60`), giá trống/âm/`= 0`/chữ/vượt trần, giá hợp lệ (`120.000đ`).
2. **MovieDAO CRUD & Validation (19 test):**
   - `getAll`, `search` (có/không khớp), chặn rỗng tên/thể loại, chặn thời lượng & giá âm/`= 0`, thêm phim & trim chuỗi, sửa phim, chặn xóa phim có suất chiếu, **chặn tăng thời lượng làm trùng 2 suất chiếu đã lên lịch**, xóa phim không liên kết.
3. **RoomDAO CRUD & Validation (17 test):**
   - `getAll`, `search`, chặn rỗng tên, chặn trùng tên (không phân biệt hoa/thường), chặn hàng/cột âm/`= 0`, `insertWithSeats` (đủ 20 ghế, 10 ghế VIP), `updateWithSeats` (sinh lại 30 ghế/12 VIP khi phòng trống, chặn đổi số ghế khi có suất chiếu, vẫn cho đổi tên phòng), chặn xóa phòng có suất chiếu, xóa phòng trống kèm xóa sạch ghế.
4. **ShowtimeDAO CRUD, Search & Conflict Detection (22 test):**
   - `getAll` (kèm JOIN tên phim & tên phòng), `search` kết hợp ngày/phòng/phim/từ khóa, chặn `startTime` null, chặn giá `= 0`/âm, chặn `RoomID` không tồn tại.
   - Chống trùng lịch: trùng hoàn toàn (`09:00`), trùng đầu (`10:00`), trùng cuối (`08:00`), **trùng qua nửa đêm (`23:00–01:00` vs `00:30`)**; cho phép chiếu nối tiếp (`11:00` sau `09:00–11:00`) và cùng giờ khác phòng.
   - `update`: cho phép dời giờ chính mình không trùng, chặn dời trùng suất khác, chặn đổi phòng khi đã bán vé; `delete`: chặn hủy suất đã bán vé, hủy thành công suất chưa bán vé.

## 3. Lệnh chạy lại kiểm thử

```bash
cd CinemaManager
mvn clean test-compile
# Chạy com.nhom9.cinema.JV13ValidationAndFlowTest với classpath gồm target/classes, target/test-classes, mssql-jdbc, flatlaf
```
