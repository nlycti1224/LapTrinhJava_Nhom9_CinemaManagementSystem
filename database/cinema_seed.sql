-- ============================================================
-- File     : cinema_seed.sql
-- Mục đích : Bơm dữ liệu mẫu tiếng Việt vào CinemaDB
--            - 2 tài khoản (admin/123456, staff/123456)
--            - 5 bộ phim
--            - 2 phòng chiếu
--            - 25 ghế/phòng (A1..E5) → tổng 50 ghế (dùng WHILE)
--            - 6 suất chiếu
--            - 5 khách hàng
--            - 5 vé mẫu
-- ============================================================

USE CinemaDB;
GO

-- ============================================================
-- 1) Làm sạch dữ liệu cũ để chạy lại an toàn (idempotent)
-- ============================================================
DELETE FROM dbo.Tickets;
DELETE FROM dbo.Showtimes;
DELETE FROM dbo.Seats;
DELETE FROM dbo.Customers;
DELETE FROM dbo.Rooms;
DELETE FROM dbo.Movies;
DELETE FROM dbo.Users;
GO

-- Reset IDENTITY về 1 để bản ghi đầu tiên có ID = 1
DBCC CHECKIDENT ('dbo.Tickets',   RESEED, 0) WITH NO_INFOMSGS;
DBCC CHECKIDENT ('dbo.Showtimes', RESEED, 0) WITH NO_INFOMSGS;
DBCC CHECKIDENT ('dbo.Seats',     RESEED, 0) WITH NO_INFOMSGS;
DBCC CHECKIDENT ('dbo.Customers', RESEED, 0) WITH NO_INFOMSGS;
DBCC CHECKIDENT ('dbo.Rooms',     RESEED, 0) WITH NO_INFOMSGS;
DBCC CHECKIDENT ('dbo.Movies',    RESEED, 0) WITH NO_INFOMSGS;
DBCC CHECKIDENT ('dbo.Users',     RESEED, 0) WITH NO_INFOMSGS;
GO

-- ============================================================
-- 2) USERS : 2 tài khoản mẫu (Admin + Staff)
-- ============================================================
INSERT INTO dbo.Users (Username, Password, FullName, Role) VALUES
    (N'admin', N'123456', N'Quản trị viên hệ thống', N'Admin'),
    (N'staff', N'123456', N'Nguyễn Nhân Viên',       N'Staff');
GO

-- ============================================================
-- 3) MOVIES : 5 bộ phim (phim Việt + 1 phim ngoại)
-- ============================================================
INSERT INTO dbo.Movies (Title, Genre, DurationMin, BasePrice, Status) VALUES
    (N'Đào, Phở và Piano',         N'Lịch sử - Tâm lý',   120, 80000, N'Đang chiếu'),
    (N'Mai',                       N'Tâm lý - Tình cảm',  140, 90000, N'Đang chiếu'),
    (N'Lật Mặt 7: Một Điều Ước',   N'Gia đình - Hài',     130, 85000, N'Đang chiếu'),
    (N'Quỷ Cẩu',                   N'Kinh dị',            110, 90000, N'Đang chiếu'),
    (N'Mufasa: Vua Sư Tử',         N'Hoạt hình',          120, 95000, N'Sắp chiếu');
GO

-- ============================================================
-- 4) ROOMS : 2 phòng chiếu, mỗi phòng 25 ghế
-- ============================================================
INSERT INTO dbo.Rooms (RoomName, TotalSeats) VALUES
    (N'Phòng chiếu 1', 25),
    (N'Phòng chiếu 2', 25);
GO

-- ============================================================
-- 5) SEATS : tự động sinh 25 ghế/phòng (A1..E5) bằng WHILE
--    - Hàng A,B,C : Thường (ExtraPrice = 0)
--    - Hàng D,E   : VIP     (ExtraPrice = 20.000đ)
-- ============================================================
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
    SET @r = 0;                      -- 0=A, 1=B, 2=C, 3=D, 4=E
    WHILE @r < 5
    BEGIN
        SET @rowChar = CHAR(ASCII('A') + @r);
        SET @c = 1;
        WHILE @c <= 5                -- 1..5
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

-- ============================================================
-- 6) SHOWTIMES : 6 suất chiếu (MovieID 1..5, RoomID 1..2)
-- ============================================================
INSERT INTO dbo.Showtimes (MovieID, RoomID, StartTime, TicketPrice) VALUES
    (1, 1, '2025-01-15T09:00:00', 80000),
    (1, 2, '2025-01-15T14:00:00', 80000),
    (2, 1, '2025-01-15T18:00:00', 90000),
    (3, 2, '2025-01-15T20:00:00', 85000),
    (4, 1, '2025-01-16T10:00:00', 90000),
    (5, 2, '2025-01-16T15:00:00', 95000);
GO

-- ============================================================
-- 7) CUSTOMERS : 5 khách hàng
-- ============================================================
INSERT INTO dbo.Customers (FullName, Phone, Points) VALUES
    (N'Nguyễn Văn An',  N'0901234567', 10),
    (N'Trần Thị Bình',  N'0912345678', 20),
    (N'Lê Văn Cường',   N'0923456789',  5),
    (N'Phạm Thị Dung',  N'0934567890', 50),
    (N'Hoàng Văn Em',   N'0945678901', 15);
GO

-- ============================================================
-- 8) TICKETS : 5 vé mẫu
--    Ghế ID: 1..25 = Phòng 1 (A1..E5)
--            26..50 = Phòng 2 (A1..E5)
--    Vé hợp lệ: Seat thuộc đúng phòng của Showtime
-- ============================================================
INSERT INTO dbo.Tickets (ShowtimeID, SeatID, CustomerID, UserID, Price, BookedAt) VALUES
    -- Suất 1 (Phòng 1) : bán ghế A1 (ID=1) & A2 (ID=2)
    (1,  1, 1, 2, 80000, '2025-01-14T08:30:00'),
    (1,  2, 2, 2, 80000, '2025-01-14T08:35:00'),
    -- Suất 2 (Phòng 2) : bán ghế A1 (ID=26)
    (2, 26, 3, 2, 80000, '2025-01-14T09:00:00'),
    -- Suất 3 (Phòng 1) : bán ghế A3 (ID=3)
    (3,  3, 4, 2, 90000, '2025-01-14T10:15:00'),
    -- Suất 4 (Phòng 2) : bán ghế A2 (ID=27)
    (4, 27, 5, 2, 85000, '2025-01-14T11:20:00');
GO

PRINT N'✅ Đã chèn xong dữ liệu mẫu vào CinemaDB.';
GO