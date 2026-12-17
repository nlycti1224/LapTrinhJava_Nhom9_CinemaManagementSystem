-- ============================================================
-- File     : cinema_schema.sql
-- Mục đích : Tạo CSDL CinemaDB + 7 bảng cho Hệ thống Quản lý
--            Rạp chiếu phim (Users, Movies, Rooms, Seats,
--            Showtimes, Customers, Tickets)
-- Chạy trên: Microsoft SQL Server (SSMS)
-- ============================================================

-- 1) Tạo database nếu chưa có
IF DB_ID('CinemaDB') IS NULL
BEGIN
    CREATE DATABASE CinemaDB;
END
GO

USE CinemaDB;
GO

-- ============================================================
-- 2) Xóa bảng cũ (nếu tồn tại) theo thứ tự phụ thuộc khóa ngoại
--    => file có thể chạy lại nhiều lần mà không lỗi
-- ============================================================
IF OBJECT_ID('dbo.Tickets','U')   IS NOT NULL DROP TABLE dbo.Tickets;
IF OBJECT_ID('dbo.Showtimes','U') IS NOT NULL DROP TABLE dbo.Showtimes;
IF OBJECT_ID('dbo.Seats','U')     IS NOT NULL DROP TABLE dbo.Seats;
IF OBJECT_ID('dbo.Customers','U') IS NOT NULL DROP TABLE dbo.Customers;
IF OBJECT_ID('dbo.Rooms','U')     IS NOT NULL DROP TABLE dbo.Rooms;
IF OBJECT_ID('dbo.Movies','U')    IS NOT NULL DROP TABLE dbo.Movies;
IF OBJECT_ID('dbo.Users','U')     IS NOT NULL DROP TABLE dbo.Users;
GO

-- ============================================================
-- 3) Bảng Users – Tài khoản người dùng (Admin/Staff)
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
-- 4) Bảng Movies – Phim
-- ============================================================
CREATE TABLE dbo.Movies (
    MovieID     INT IDENTITY(1,1) NOT NULL,
    Title       NVARCHAR(200)     NOT NULL,
    Genre       NVARCHAR(100)     NULL,
    DurationMin INT               NOT NULL,
    BasePrice   DECIMAL(10,2)     NOT NULL,
    Status      NVARCHAR(50)      NOT NULL,
    CONSTRAINT PK_Movies PRIMARY KEY (MovieID)
);
GO

-- ============================================================
-- 5) Bảng Rooms – Phòng chiếu
-- ============================================================
CREATE TABLE dbo.Rooms (
    RoomID     INT IDENTITY(1,1) NOT NULL,
    RoomName   NVARCHAR(50)      NOT NULL,
    TotalSeats INT               NOT NULL,
    CONSTRAINT PK_Rooms PRIMARY KEY (RoomID)
);
GO

-- ============================================================
-- 6) Bảng Seats – Ghế ngồi
-- ============================================================
CREATE TABLE dbo.Seats (
    SeatID     INT IDENTITY(1,1) NOT NULL,
    RoomID     INT               NOT NULL,
    SeatCode   NVARCHAR(10)      NOT NULL,
    SeatType   NVARCHAR(20)      NOT NULL,
    ExtraPrice DECIMAL(10,2)     NOT NULL CONSTRAINT DF_Seats_ExtraPrice DEFAULT (0),
    CONSTRAINT PK_Seats PRIMARY KEY (SeatID),
    CONSTRAINT FK_Seats_Rooms      FOREIGN KEY (RoomID) REFERENCES dbo.Rooms(RoomID),
    CONSTRAINT UQ_Seats_Room_Code  UNIQUE (RoomID, SeatCode)   -- 1 phòng không trùng mã ghế
);
GO

-- ============================================================
-- 7) Bảng Showtimes – Suất chiếu
-- ============================================================
CREATE TABLE dbo.Showtimes (
    ShowtimeID  INT IDENTITY(1,1) NOT NULL,
    MovieID     INT               NOT NULL,
    RoomID      INT               NOT NULL,
    StartTime   DATETIME          NOT NULL,
    TicketPrice DECIMAL(10,2)     NOT NULL,
    CONSTRAINT PK_Showtimes PRIMARY KEY (ShowtimeID),
    CONSTRAINT FK_Showtimes_Movies FOREIGN KEY (MovieID) REFERENCES dbo.Movies(MovieID),
    CONSTRAINT FK_Showtimes_Rooms  FOREIGN KEY (RoomID)  REFERENCES dbo.Rooms(RoomID)
);
GO

-- ============================================================
-- 8) Bảng Customers – Khách hàng
-- ============================================================
CREATE TABLE dbo.Customers (
    CustomerID INT IDENTITY(1,1) NOT NULL,
    FullName   NVARCHAR(100)     NOT NULL,
    Phone      NVARCHAR(20)      NOT NULL,
    Points     INT               NOT NULL CONSTRAINT DF_Customers_Points DEFAULT (0),
    CONSTRAINT PK_Customers         PRIMARY KEY (CustomerID),
    CONSTRAINT UQ_Customers_Phone   UNIQUE (Phone)
);
GO

-- ============================================================
-- 9) Bảng Tickets – Vé đã bán
-- ============================================================
CREATE TABLE dbo.Tickets (
    TicketID   INT IDENTITY(1,1) NOT NULL,
    ShowtimeID INT               NOT NULL,
    SeatID     INT               NOT NULL,
    CustomerID INT               NULL,      -- NULL = vé vãng lai
    UserID     INT               NOT NULL,
    Price      DECIMAL(10,2)     NOT NULL,
    BookedAt   DATETIME          NOT NULL CONSTRAINT DF_Tickets_BookedAt DEFAULT (GETDATE()),
    CONSTRAINT PK_Tickets PRIMARY KEY (TicketID),
    CONSTRAINT FK_Tickets_Showtimes FOREIGN KEY (ShowtimeID) REFERENCES dbo.Showtimes(ShowtimeID),
    CONSTRAINT FK_Tickets_Seats     FOREIGN KEY (SeatID)     REFERENCES dbo.Seats(SeatID),
    CONSTRAINT FK_Tickets_Customers FOREIGN KEY (CustomerID) REFERENCES dbo.Customers(CustomerID),
    CONSTRAINT FK_Tickets_Users     FOREIGN KEY (UserID)     REFERENCES dbo.Users(UserID),
    -- 1 suất chiếu không thể bán trùng 1 ghế 2 lần
    CONSTRAINT UQ_Showtime_Seat UNIQUE (ShowtimeID, SeatID)
);
GO

PRINT N'✅ Đã tạo CSDL CinemaDB gồm 7 bảng thành công.';
GO