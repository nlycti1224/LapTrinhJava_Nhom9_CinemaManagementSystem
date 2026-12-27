-- =====================================================================
-- File     : cinema_full_final.sql
-- Dự án    : Quản lý Rạp chiếu phim - CinemaDB (Nhóm 9)
-- Mục đích : Script SQL bản cuối, chạy 1 lần là có đủ:
--            - Database CinemaDB + 7 bảng + ràng buộc CHECK/UNIQUE/FK
--            - 2 tài khoản mẫu, 8 phim, 3 phòng, 75 ghế (A1..E5 x 3),
--              10 suất chiếu, 10 khách hàng, 15 vé đã bán
-- Chạy an toàn nhiều lần (F5 nhiều lần không lỗi đỏ)
-- =====================================================================

USE master;
GO

-- Tạo DB nếu chưa có
IF DB_ID('CinemaDB') IS NULL
BEGIN
    CREATE DATABASE CinemaDB;
END
GO

USE CinemaDB;
GO

-- Xóa bảng cũ theo thứ tự phụ thuộc khóa ngoại
IF OBJECT_ID('dbo.Tickets','U')   IS NOT NULL DROP TABLE dbo.Tickets;
IF OBJECT_ID('dbo.Showtimes','U') IS NOT NULL DROP TABLE dbo.Showtimes;
IF OBJECT_ID('dbo.Seats','U')     IS NOT NULL DROP TABLE dbo.Seats;
IF OBJECT_ID('dbo.Customers','U') IS NOT NULL DROP TABLE dbo.Customers;
IF OBJECT_ID('dbo.Rooms','U')     IS NOT NULL DROP TABLE dbo.Rooms;
IF OBJECT_ID('dbo.Movies','U')    IS NOT NULL DROP TABLE dbo.Movies;
IF OBJECT_ID('dbo.Users','U')     IS NOT NULL DROP TABLE dbo.Users;
GO

-- ============================================================
-- 1) USERS
-- ============================================================
CREATE TABLE dbo.Users (
    UserID   INT IDENTITY(1,1) NOT NULL,
    Username NVARCHAR(50)      NOT NULL,
    Password NVARCHAR(255)     NOT NULL,
    FullName NVARCHAR(100)     NOT NULL,
    Role     NVARCHAR(20)      NOT NULL,
    CONSTRAINT PK_Users          PRIMARY KEY (UserID),
    CONSTRAINT UQ_Users_Username UNIQUE (Username)
);
GO

-- ============================================================
-- 2) MOVIES (có CHECK DurationMin > 0, BasePrice >= 0)
-- ============================================================
CREATE TABLE dbo.Movies (
    MovieID     INT IDENTITY(1,1) NOT NULL,
    Title       NVARCHAR(200)     NOT NULL,
    Genre       NVARCHAR(100)     NULL,
    DurationMin INT               NOT NULL,
    BasePrice   DECIMAL(10,2)     NOT NULL,
    Status      NVARCHAR(50)      NOT NULL,
    CONSTRAINT PK_Movies             PRIMARY KEY (MovieID),
    CONSTRAINT CK_Movies_DurationMin CHECK (DurationMin > 0),
    CONSTRAINT CK_Movies_BasePrice   CHECK (BasePrice >= 0)
);
GO

-- ============================================================
-- 3) ROOMS
-- ============================================================
CREATE TABLE dbo.Rooms (
    RoomID     INT IDENTITY(1,1) NOT NULL,
    RoomName   NVARCHAR(50)      NOT NULL,
    TotalSeats INT               NOT NULL,
    CONSTRAINT PK_Rooms       PRIMARY KEY (RoomID),
    CONSTRAINT CK_Rooms_Seats CHECK (TotalSeats > 0)
);
GO

-- ============================================================
-- 4) SEATS
-- ============================================================
CREATE TABLE dbo.Seats (
    SeatID     INT IDENTITY(1,1) NOT NULL,
    RoomID     INT               NOT NULL,
    SeatCode   NVARCHAR(10)      NOT NULL,
    SeatType   NVARCHAR(20)      NOT NULL,
    ExtraPrice DECIMAL(10,2)     NOT NULL CONSTRAINT DF_Seats_ExtraPrice DEFAULT (0),
    CONSTRAINT PK_Seats           PRIMARY KEY (SeatID),
    CONSTRAINT FK_Seats_Rooms     FOREIGN KEY (RoomID) REFERENCES dbo.Rooms(RoomID),
    CONSTRAINT UQ_Seats_Room_Code UNIQUE (RoomID, SeatCode),
    CONSTRAINT CK_Seats_ExtraPrice CHECK (ExtraPrice >= 0)
);
GO

-- ============================================================
-- 5) SHOWTIMES
-- ============================================================
CREATE TABLE dbo.Showtimes (
    ShowtimeID  INT IDENTITY(1,1) NOT NULL,
    MovieID     INT               NOT NULL,
    RoomID      INT               NOT NULL,
    StartTime   DATETIME          NOT NULL,
    TicketPrice DECIMAL(10,2)     NOT NULL,
    CONSTRAINT PK_Showtimes            PRIMARY KEY (ShowtimeID),
    CONSTRAINT FK_Showtimes_Movies     FOREIGN KEY (MovieID) REFERENCES dbo.Movies(MovieID),
    CONSTRAINT FK_Showtimes_Rooms      FOREIGN KEY (RoomID)  REFERENCES dbo.Rooms(RoomID),
    CONSTRAINT CK_Showtimes_TicketPrice CHECK (TicketPrice >= 0)
);
GO

-- ============================================================
-- 6) CUSTOMERS (có CHECK Points >= 0)
-- ============================================================
CREATE TABLE dbo.Customers (
    CustomerID INT IDENTITY(1,1) NOT NULL,
    FullName   NVARCHAR(100)     NOT NULL,
    Phone      NVARCHAR(20)      NOT NULL,
    Points     INT               NOT NULL CONSTRAINT DF_Customers_Points DEFAULT (0),
    CONSTRAINT PK_Customers       PRIMARY KEY (CustomerID),
    CONSTRAINT UQ_Customers_Phone UNIQUE (Phone),
    CONSTRAINT CK_Customers_Points CHECK (Points >= 0)
);
GO

-- ============================================================
-- 7) TICKETS (có UNIQUE(ShowtimeID, SeatID) chống bán trùng ghế)
-- ============================================================
CREATE TABLE dbo.Tickets (
    TicketID   INT IDENTITY(1,1) NOT NULL,
    ShowtimeID INT               NOT NULL,
    SeatID     INT               NOT NULL,
    CustomerID INT               NULL,
    UserID     INT               NOT NULL,
    Price      DECIMAL(10,2)     NOT NULL,
    BookedAt   DATETIME          NOT NULL CONSTRAINT DF_Tickets_BookedAt DEFAULT (GETDATE()),
    CONSTRAINT PK_Tickets              PRIMARY KEY (TicketID),
    CONSTRAINT FK_Tickets_Showtimes    FOREIGN KEY (ShowtimeID) REFERENCES dbo.Showtimes(ShowtimeID),
    CONSTRAINT FK_Tickets_Seats        FOREIGN KEY (SeatID)     REFERENCES dbo.Seats(SeatID),
    CONSTRAINT FK_Tickets_Customers    FOREIGN KEY (CustomerID) REFERENCES dbo.Customers(CustomerID),
    CONSTRAINT FK_Tickets_Users        FOREIGN KEY (UserID)     REFERENCES dbo.Users(UserID),
    CONSTRAINT UQ_Showtime_Seat        UNIQUE (ShowtimeID, SeatID),
    CONSTRAINT CK_Tickets_Price        CHECK (Price >= 0)
);
GO

-- ============================================================
-- DỮ LIỆU MẪU
-- ============================================================

-- 1) Users: 2 tài khoản
INSERT INTO dbo.Users (Username, Password, FullName, Role) VALUES
    (N'admin', N'123456', N'Quản trị viên hệ thống', N'Admin'),
    (N'staff', N'123456', N'Nguyễn Nhân Viên',       N'Staff');
GO

-- 2) Movies: 8 phim hot nhiều thể loại
INSERT INTO dbo.Movies (Title, Genre, DurationMin, BasePrice, Status) VALUES
    (N'Đào, Phở và Piano',                 N'Lịch sử - Tâm lý',       120,  80000, N'Đang chiếu'),
    (N'Mai',                               N'Tâm lý - Tình cảm',      140,  90000, N'Đang chiếu'),
    (N'Lật Mặt 7: Một Điều Ước',           N'Gia đình - Hài',         130,  85000, N'Đang chiếu'),
    (N'Quỷ Cẩu',                           N'Kinh dị',                110,  90000, N'Đang chiếu'),
    (N'Mufasa: Vua Sư Tử',                 N'Hoạt hình',              120,  95000, N'Sắp chiếu'),
    (N'Bộ Tứ Báo Thủ',                     N'Hài - Hành động',        135,  90000, N'Đang chiếu'),
    (N'Anh Trai Vượt Ngàn Chông Gai',      N'Âm nhạc - Concert',      150, 120000, N'Đang chiếu'),
    (N'Dune: Hành Tinh Cát - Phần Hai',    N'Khoa học viễn tưởng',    166, 100000, N'Đang chiếu');
GO

-- 3) Rooms: 3 phòng, mỗi phòng 25 ghế
INSERT INTO dbo.Rooms (RoomName, TotalSeats) VALUES
    (N'Phòng chiếu 1',       25),
    (N'Phòng chiếu 2',       25),
    (N'Phòng chiếu 3 - IMAX', 25);
GO

-- 4) Seats: tự động sinh 25 ghế/phòng (A1..E5) bằng WHILE
--    Hàng A,B,C: Thường (ExtraPrice = 0)
--    Hàng D,E  : VIP    (ExtraPrice = 20000)
DECLARE @roomID   INT;
DECLARE @minRoom  INT;
DECLARE @maxRoom  INT;
DECLARE @r        INT;
DECLARE @c        INT;
DECLARE @rowChar  CHAR(1);
DECLARE @seatCode NVARCHAR(10);
DECLARE @seatType NVARCHAR(20);
DECLARE @extra    DECIMAL(10,2);

SELECT @minRoom = MIN(RoomID), @maxRoom = MAX(RoomID) FROM dbo.Rooms;
SET @roomID = @minRoom;

WHILE @roomID <= @maxRoom
BEGIN
    SET @r = 0;
    WHILE @r < 5
    BEGIN
        SET @rowChar = CHAR(ASCII('A') + @r);
        SET @c = 1;
        WHILE @c <= 5
        BEGIN
            SET @seatCode = @rowChar + CAST(@c AS NVARCHAR(2));

            IF @rowChar IN ('D','E')
            BEGIN
                SET @seatType = N'VIP';
                SET @extra    = 20000;
            END
            ELSE
            BEGIN
                SET @seatType = N'Thường';
                SET @extra    = 0;
            END

            INSERT INTO dbo.Seats (RoomID, SeatCode, SeatType, ExtraPrice)
            VALUES (@roomID, @seatCode, @seatType, @extra);

            SET @c = @c + 1;
        END
        SET @r = @r + 1;
    END
    SET @roomID = @roomID + 1;
END
GO

-- 5) Showtimes: 10 suất chiếu rải đều các ngày gần đây (tính theo GETDATE())
--    Room 1 chiếm SeatID 1..25 | Room 2: 26..50 | Room 3: 51..75
-- 5) Showtimes: 10 suất chiếu rải đều các ngày gần đây
DECLARE @today DATETIME = CAST(CAST(GETDATE() AS DATE) AS DATETIME);

INSERT INTO dbo.Showtimes (MovieID, RoomID, StartTime, TicketPrice) VALUES
    (1, 1, DATEADD(HOUR,  9, DATEADD(DAY, -5, @today)),  80000),
    (2, 2, DATEADD(HOUR, 14, DATEADD(DAY, -5, @today)),  90000),
    (3, 1, DATEADD(HOUR, 19, DATEADD(DAY, -4, @today)),  85000),
    (4, 3, DATEADD(HOUR, 20, DATEADD(DAY, -4, @today)),  90000),
    (5, 2, DATEADD(HOUR, 10, DATEADD(DAY, -3, @today)),  95000),
    (6, 1, DATEADD(HOUR, 15, DATEADD(DAY, -3, @today)),  90000),
    (7, 3, DATEADD(HOUR, 18, DATEADD(DAY, -2, @today)), 120000),
    (8, 2, DATEADD(HOUR, 21, DATEADD(DAY, -2, @today)), 100000),
    (2, 1, DATEADD(HOUR, 19, DATEADD(DAY, -1, @today)),  90000),
    (7, 3, DATEADD(HOUR, 20, @today),                   120000);
GO
-- 6) Customers: 10 khách hàng thân thiết
INSERT INTO dbo.Customers (FullName, Phone, Points) VALUES
    (N'Nguyễn Văn An',    N'0901234567',  10),
    (N'Trần Thị Bình',    N'0912345678',  20),
    (N'Lê Văn Cường',     N'0923456789',   5),
    (N'Phạm Thị Dung',    N'0934567890',  50),
    (N'Hoàng Văn Em',     N'0945678901',  15),
    (N'Vũ Thị Phương',    N'0956789012',  30),
    (N'Đặng Văn Giang',   N'0967890123',  40),
    (N'Bùi Thị Hoa',      N'0978901234',  25),
    (N'Đỗ Văn Khánh',     N'0989012345',  60),
    (N'Ngô Thị Lan',      N'0990123456', 100);
GO

-- 7) Tickets: 15 vé đã bán rải nhiều ngày (phục vụ màn hình Thống kê doanh thu)
--    Lưu ý ghế phải thuộc đúng phòng của suất chiếu:
--    ST1 (R1) -> seat 1,2,3,4
--    ST2 (R2) -> seat 26,27,28
--    ST3 (R1) -> seat 5,6
--    ST4 (R3) -> seat 51,52
--    ST5 (R2) -> seat 29,30
--    ST6 (R1) -> seat 7,8
--    ST7 (R3) -> seat 53
--    ST8 (R2) -> seat 31
--    ST9 (R1) -> seat 9
--    ST10(R3) -> seat 54
-- 7) Tickets: 15 vé đã bán rải nhiều ngày (phục vụ Thống kê doanh thu)
DECLARE @today DATETIME = CAST(CAST(GETDATE() AS DATE) AS DATETIME);

INSERT INTO dbo.Tickets (ShowtimeID, SeatID, CustomerID, UserID, Price, BookedAt) VALUES
    -- Ngày -5
    (1,   1, 1,    2,  80000, DATEADD(HOUR, -2, DATEADD(HOUR,  9, DATEADD(DAY, -5, @today)))),
    (1,   2, 2,    2,  80000, DATEADD(HOUR, -1, DATEADD(HOUR,  9, DATEADD(DAY, -5, @today)))),
    (1,   3, 3,    2, 100000, DATEADD(HOUR, -1, DATEADD(HOUR,  9, DATEADD(DAY, -5, @today)))),
    (1,   4, NULL, 1, 100000, DATEADD(MINUTE,-30, DATEADD(HOUR,  9, DATEADD(DAY, -5, @today)))),
    (2,  26, 4,    2,  90000, DATEADD(HOUR, -3, DATEADD(HOUR, 14, DATEADD(DAY, -5, @today)))),
    (2,  27, 5,    2,  90000, DATEADD(HOUR, -2, DATEADD(HOUR, 14, DATEADD(DAY, -5, @today)))),
    (2,  28, 6,    2, 110000, DATEADD(HOUR, -1, DATEADD(HOUR, 14, DATEADD(DAY, -5, @today)))),
    -- Ngày -4
    (3,   5, 7,    2,  85000, DATEADD(HOUR, -2, DATEADD(HOUR, 19, DATEADD(DAY, -4, @today)))),
    (3,   6, 8,    2,  85000, DATEADD(HOUR, -1, DATEADD(HOUR, 19, DATEADD(DAY, -4, @today)))),
    (4,  51, 9,    2,  90000, DATEADD(HOUR, -2, DATEADD(HOUR, 20, DATEADD(DAY, -4, @today)))),
    (4,  52, 10,   2, 110000, DATEADD(HOUR, -1, DATEADD(HOUR, 20, DATEADD(DAY, -4, @today)))),
    -- Ngày -3
    (5,  29, 1,    2,  95000, DATEADD(HOUR, -2, DATEADD(HOUR, 10, DATEADD(DAY, -3, @today)))),
    (6,   7, 2,    2,  90000, DATEADD(HOUR, -1, DATEADD(HOUR, 15, DATEADD(DAY, -3, @today)))),
    (6,   8, 3,    2, 110000, DATEADD(MINUTE,-45, DATEADD(HOUR, 15, DATEADD(DAY, -3, @today)))),
    -- Ngày -2
    (7,  53, 4,    2, 120000, DATEADD(HOUR, -2, DATEADD(HOUR, 18, DATEADD(DAY, -2, @today))));
GO
PRINT N'✅ Đã dựng xong CinemaDB bản cuối + dữ liệu demo đẹp.';
GO

-- ============================================================
-- KIỂM TRA NHANH (chạy kèm sau khi dựng)
-- ============================================================
SELECT 'Users'     AS Bang, COUNT(*) AS SoDong FROM dbo.Users
UNION ALL SELECT 'Movies',    COUNT(*) FROM dbo.Movies
UNION ALL SELECT 'Rooms',     COUNT(*) FROM dbo.Rooms
UNION ALL SELECT 'Seats',     COUNT(*) FROM dbo.Seats
UNION ALL SELECT 'Showtimes', COUNT(*) FROM dbo.Showtimes
UNION ALL SELECT 'Customers', COUNT(*) FROM dbo.Customers
UNION ALL SELECT 'Tickets',   COUNT(*) FROM dbo.Tickets;
GO