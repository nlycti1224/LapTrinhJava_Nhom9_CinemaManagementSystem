# 🗄️ CinemaDB — Hướng dẫn dựng CSDL trong 1 phút

Tài liệu này hướng dẫn cách dựng database `CinemaDB` cho ứng dụng **Quản lý Rạp chiếu phim (Nhóm 9)** chỉ trong 4 bước.

---

## ⚡ 4 bước dựng DB

### Bước 1 — Bật cổng TCP/IP 1433 cho SQL Server
1. Mở **SQL Server Configuration Manager**.
2. Vào **SQL Server Network Configuration → Protocols for SQLEXPRESS** *(hoặc MSSQLSERVER nếu bạn cài bản thường)*.
3. Chuột phải **TCP/IP → Enable**.
4. Đúp **TCP/IP → tab IP Addresses → cuối trang mục IPAll**:
   - Xóa trống ô **TCP Dynamic Ports**
   - Ô **TCP Port** gõ `1433`
   - Bấm **OK**
5. Vào **SQL Server Services → chuột phải SQL Server (SQLEXPRESS/MSSQLSERVER) → Restart**.

---

### Bước 2 — Chạy file SQL trong SSMS
1. Mở **SQL Server Management Studio (SSMS)** → Connect.
2. Mở file **`database/cinema_full_final.sql`** (File → Open → File…).
3. Bấm **F5** để chạy.
4. Kết quả: database `CinemaDB` được tạo đủ **7 bảng** + dữ liệu mẫu:
   - 2 tài khoản, 8 phim, 3 phòng, 75 ghế, 10 suất chiếu, 10 khách hàng, 15 vé.
   - **Chạy lại F5 nhiều lần cũng không lỗi** (script tự xóa bảng cũ trước khi tạo lại).

---

### Bước 3 — Sửa `USER / PASS` trong `DBConnection.java`
Mở file `src/main/java/com/nhom9/cinema/util/DBConnection.java`, sửa 2 dòng:

```java
private static final String USER = "sa";
private static final String PASS = "123456"; // mật khẩu SQL Server của bạn
```

- Nếu SQL Server của bạn là **SQLEXPRESS**, đảm bảo URL đang là:
```java
"jdbc:sqlserver://localhost\\SQLEXPRESS;databaseName=CinemaDB"
+ ";encrypt=true;trustServerCertificate=true"
```
- Nếu là bản **MSSQLSERVER** tiêu chuẩn + đã bật port 1433:
```java
"jdbc:sqlserver://localhost:1433;databaseName=CinemaDB"
+ ";encrypt=true;trustServerCertificate=true"
```

---

### Bước 4 — Chạy ứng dụng từ `LoginFrame`
1. Trong NetBeans, chuột phải `LoginFrame.java` → **Run File** (hoặc Run Project).
2. Đăng nhập bằng tài khoản mẫu:

| Username | Password | Vai trò |
|---|---|---|
| `admin` | `123456` | Admin |
| `staff` | `123456` | Nhân viên |

3. Lướt qua 5 màn hình (Phim, Suất chiếu, Bán vé, Khách hàng, Thống kê) để chắc chắn đã lên dữ liệu đẹp.

---

## 🧱 Cấu trúc 7 bảng

| Bảng | Vai trò |
|---|---|
| `Users` | Tài khoản đăng nhập (Admin / Staff) |
| `Movies` | Danh sách phim |
| `Rooms` | Phòng chiếu |
| `Seats` | Ghế ngồi (mỗi phòng A1..E5) |
| `Showtimes` | Suất chiếu |
| `Customers` | Khách hàng |
| `Tickets` | Vé đã bán |

### Ràng buộc quan trọng đã bật
- `UNIQUE(ShowtimeID, SeatID)` → chống bán trùng ghế trong cùng suất chiếu.
- `CHECK(DurationMin > 0)`, `CHECK(BasePrice >= 0)` trên `Movies`.
- `CHECK(Points >= 0)` trên `Customers`.
- `UNIQUE(Username)`, `UNIQUE(Phone)`, `UNIQUE(RoomID, SeatCode)`.

---

## ❓ Lỗi thường gặp

| Lỗi | Cách sửa |
|---|---|
| `Login failed for user 'sa' (18456)` | Bật `sa` trong SSMS → Security → Logins → `sa` → Properties → Status = Enabled; đặt lại mật khẩu; chuyển server sang **Mixed Mode**; Restart SQL Server. |
| `The TCP/IP connection to localhost:1433 has failed` | Chưa bật TCP/IP 1433 → làm lại Bước 1. |
| `Cannot open database CinemaDB` | Chưa chạy `cinema_full_final.sql` trong SSMS → làm lại Bước 2. |
| `ClassNotFoundException: SQLServerDriver` | Thiếu thư viện `mssql-jdbc` trong project → kiểm tra **Dependencies** trong NetBeans. |

---

© Nhóm 9 — Quản lý Rạp chiếu phim (CinemaDB)