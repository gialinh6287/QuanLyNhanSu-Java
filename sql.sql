-- Dùng database QUANLYNHANSU
USE QUANLYNHANSU;
GO

-- Xóa các bảng cũ theo thứ tự ngược lại (nếu có) để tránh lỗi trùng lặp
DROP TABLE IF EXISTS TaiKhoan;
DROP TABLE IF EXISTS NhanVien;
DROP TABLE IF EXISTS ChucVu;
DROP TABLE IF EXISTS PhongBan;
GO

-- 1. Bảng Phòng Ban
CREATE TABLE PhongBan (
    MaPB VARCHAR(10) PRIMARY KEY,
    TenPB NVARCHAR(50) NOT NULL,
    MoTa NVARCHAR(255)
);

-- 2. Bảng Chức Vụ
CREATE TABLE ChucVu (
    MaCV VARCHAR(10) PRIMARY KEY,
    TenCV NVARCHAR(50) NOT NULL,
    PhuCapChucVu FLOAT
);

-- 3. Bảng Nhân Viên
CREATE TABLE NhanVien (
    MaNV VARCHAR(10) PRIMARY KEY,
    HoTen NVARCHAR(50) NOT NULL,
    GioiTinh NVARCHAR(10),
    NgaySinh DATE,
    SDT VARCHAR(15),
    CCCD VARCHAR(12) UNIQUE,     
    Email VARCHAR(100) UNIQUE,   
    MaPB VARCHAR(10),
    MaCV VARCHAR(10),
    TrangThai NVARCHAR(50),
    FOREIGN KEY (MaPB) REFERENCES PhongBan(MaPB),
    FOREIGN KEY (MaCV) REFERENCES ChucVu(MaCV)
);

-- 4. Bảng Tài Khoản
CREATE TABLE TaiKhoan (
    TenDangNhap VARCHAR(50) PRIMARY KEY,
    MatKhau VARCHAR(50) NOT NULL,
    QuyenHan NVARCHAR(20) DEFAULT N'Nhân viên',
    MaNV VARCHAR(10),
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV)
);

USE QuanLyNhanSu;
GO

CREATE TABLE dbo.ChamCong (
    MaCC VARCHAR(20) NOT NULL PRIMARY KEY,
    MaNV VARCHAR(10) NOT NULL,
    Thang INT NOT NULL CHECK (Thang BETWEEN 1 AND 12),
    Nam INT NOT NULL,
    SoNgayThuong FLOAT NOT NULL DEFAULT 0,
    SoNgayCuoiTuan FLOAT NOT NULL DEFAULT 0,
    CONSTRAINT FK_ChamCong_NhanVien FOREIGN KEY (MaNV) REFERENCES dbo.NhanVien(MaNV)
);

CREATE TABLE dbo.NghiPhep (
    MaNghiPhep VARCHAR(20) NOT NULL PRIMARY KEY,
    MaNV VARCHAR(10) NOT NULL,
    LoaiNghiPhep NVARCHAR(50) NOT NULL,
    TuNgay DATE NOT NULL,
    DenNgay DATE NOT NULL,
    LyDo NVARCHAR(255) NULL,
    TrangThaiDuyet NVARCHAR(30) NOT NULL DEFAULT N'Chờ duyệt',
    CONSTRAINT FK_NghiPhep_NhanVien FOREIGN KEY (MaNV) REFERENCES dbo.NhanVien(MaNV)
);

USE QuanLyNhanSu;
GO
CREATE TABLE HopDongLaoDong (
    MaHD VARCHAR(20) PRIMARY KEY,
    MaNV VARCHAR(10) NOT NULL,
    LoaiHopDong NVARCHAR(100) NOT NULL,
    NgayKy DATE NOT NULL,
    NgayHetHan DATE NULL, -- Cho phép NULL với hợp đồng không xác định thời hạn
    LuongThoaThuan DECIMAL(18, 0) NOT NULL,
    TrangThai NVARCHAR(50) NOT NULL,
    CONSTRAINT FK_HopDong_NhanVien FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV)
);
GO

-- Thêm sẵn 1-2 dòng dữ liệu mẫu 
INSERT INTO HopDongLaoDong (MaHD, MaNV, LoaiHopDong, NgayKy, NgayHetHan, LuongThoaThuan, TrangThai)
VALUES 
('HD2026001', 'NV01', N'Hợp đồng xác định thời hạn (12 tháng)', '2026-01-15', '2027-01-15', 12000000, N'Đang hiệu lực'),
('HD2026002', 'NV02', N'Hợp đồng không xác định thời hạn', '2025-06-01', NULL, 18000000, N'Đang hiệu lực');
GO

USE QuanLyNhanSu;
GO

CREATE TABLE BaoHiem (
    MaBH VARCHAR(20) PRIMARY KEY,
    MaNV VARCHAR(10) NOT NULL UNIQUE,
    SoSoBHXH VARCHAR(30) NOT NULL UNIQUE,
    SoBHYT VARCHAR(30) NOT NULL UNIQUE,
    MucDongBH DECIMAL(5, 2) NOT NULL CHECK (MucDongBH > 0 AND MucDongBH <= 50),
    NoiKhamChuaBenh NVARCHAR(150) NOT NULL,
    CONSTRAINT FK_BaoHiem_NhanVien FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV)
);
GO

CREATE TABLE KhenThuongKyLuat (
    MaKTKL VARCHAR(20) PRIMARY KEY,
    MaNV VARCHAR(10) NOT NULL,
    Loai NVARCHAR(20) NOT NULL CHECK (Loai IN (N'Khen thưởng', N'Kỷ luật')),
    SoTien DECIMAL(18, 0) NOT NULL CHECK (SoTien > 0),
    LyDo NVARCHAR(255) NOT NULL,
    NgayQuyetDinh DATE NOT NULL,
    CONSTRAINT FK_KTKL_NhanVien FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV)
);
GO

-- Dữ liệu mẫu để test 
INSERT INTO BaoHiem (MaBH, MaNV, SoSoBHXH, SoBHYT, MucDongBH, NoiKhamChuaBenh)
VALUES
    ('BH001', 'NV01', '7912345678', 'DN4012345678901', 10.50, N'Bệnh viện Đa khoa Hà Nội');
GO

INSERT INTO KhenThuongKyLuat (MaKTKL, MaNV, Loai, SoTien, LyDo, NgayQuyetDinh)
VALUES
    ('KT001', 'NV01', N'Khen thưởng', 1000000, N'Hoàn thành tốt nhiệm vụ tháng', '2026-11-10'),
    ('KL001', 'NV02', N'Kỷ luật', 300000, N'Đi làm muộn nhiều lần trong tháng', '2026-11-15');
GO

USE QuanLyNhanSu;
GO
IF OBJECT_ID(N'dbo.BangLuong', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.BangLuong (
        MaLuong     VARCHAR(20)     NOT NULL PRIMARY KEY,
        MaNV        VARCHAR(10)     NOT NULL,
        ThangNam    VARCHAR(7)      NOT NULL, -- Định dạng YYYY-MM, ví dụ: 2026-11
        LuongCoBan  DECIMAL(18, 2)  NOT NULL DEFAULT 0,
        TienThuong  DECIMAL(18, 2)  NOT NULL DEFAULT 0,
        TienPhat    DECIMAL(18, 2)  NOT NULL DEFAULT 0,
        KhauTruBH   DECIMAL(18, 2)  NOT NULL DEFAULT 0,
        ThucLinh    DECIMAL(18, 2)  NOT NULL DEFAULT 0,
        GhiChu      NVARCHAR(255)   NULL,

        CONSTRAINT FK_BangLuong_NhanVien
            FOREIGN KEY (MaNV) REFERENCES dbo.NhanVien(MaNV),

        CONSTRAINT UQ_BangLuong_MaNV_ThangNam
            UNIQUE (MaNV, ThangNam)
    );
END
GO

USE QuanLyNhanSu;
GO
-- Tài khoản quản trị (tên đăng nhập: ADMIN, mật khẩu tự chọn: 123456)
INSERT INTO TaiKhoan (TenDangNhap, MatKhau, QuyenHan, MaNV)
VALUES ('ADMIN', '123456', N'Admin', NULL);

-- Tài khoản nhân viên (tên đăng nhập theo Mã nhân viên: NV01, mật khẩu tự chọn: 123456)
INSERT INTO TaiKhoan (TenDangNhap, MatKhau, QuyenHan, MaNV)
VALUES ('NV01', '123456', N'Nhân viên', NULL);




USE QuanLyNhanSu;
GO

SET NOCOUNT ON;
GO

IF OBJECT_ID(N'dbo.CaLamViec', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.CaLamViec (
        MaCa VARCHAR(20) PRIMARY KEY,
        TenCa NVARCHAR(50) NOT NULL,
        GioVao VARCHAR(10) NOT NULL,
        GioRa VARCHAR(10) NOT NULL
    );
END
GO

-- 1. Xóa dữ liệu cũ theo đúng thứ tự khóa ngoại (không xóa cấu trúc bảng)
DELETE FROM dbo.BangLuong;
DELETE FROM dbo.KhenThuongKyLuat;
DELETE FROM dbo.BaoHiem;
DELETE FROM dbo.HopDongLaoDong;
DELETE FROM dbo.NghiPhep;
DELETE FROM dbo.ChamCong;
DELETE FROM dbo.TaiKhoan;
DELETE FROM dbo.NhanVien;
DELETE FROM dbo.ChucVu;
DELETE FROM dbo.PhongBan;
DELETE FROM dbo.CaLamViec;
GO

-- 2. Đổ danh mục CaLamViec (4 bản ghi)
INSERT INTO dbo.CaLamViec (MaCa, TenCa, GioVao, GioRa)
VALUES
    ('CA01', N'Ca sáng', '07:30', '11:30'),
    ('CA02', N'Ca chiều', '13:00', '17:00'),
    ('CA03', N'Ca đêm', '22:00', '06:00'),
    ('CA04', N'Ca hành chính', '08:00', '17:00');
GO

-- 3. Đổ danh mục PhongBan (8 bản ghi)
INSERT INTO dbo.PhongBan (MaPB, TenPB, MoTa)
VALUES
    ('PB01', N'Phòng Nhân sự', N'Tuyển dụng, đào tạo, chế độ và hồ sơ nhân viên'),
    ('PB02', N'Phòng Kế toán - Tài chính', N'Quản lý ngân sách, hóa đơn, thuế và tính lương'),
    ('PB03', N'Phòng Công nghệ thông tin', N'Phát triển phần mềm, quản trị hệ thống và hạ tầng mạng'),
    ('PB04', N'Phòng Kinh doanh', N'Phát triển khách hàng, bán hàng và doanh thu'),
    ('PB05', N'Phòng Marketing', N'Truyền thông thương hiệu, chiến dịch và nội dung số'),
    ('PB06', N'Phòng Hành chính - Tổng hợp', N'Văn thư, quản trị văn phòng và hậu cần'),
    ('PB07', N'Phòng Sản xuất & Vận hành', N'Điều phối quy trình vận hành và chất lượng'),
    ('PB08', N'Phòng Chăm sóc khách hàng', N'Hỗ trợ, tiếp nhận phản hồi và giữ chân khách hàng');
GO

-- 4. Đổ danh mục ChucVu (8 bản ghi)
INSERT INTO dbo.ChucVu (MaCV, TenCV, PhuCapChucVu)
VALUES
    ('CV01', N'Thực tập sinh', 500000),
    ('CV02', N'Nhân viên', 1000000),
    ('CV03', N'Chuyên viên', 2000000),
    ('CV04', N'Nhân viên cao cấp', 3000000),
    ('CV05', N'Tổ trưởng', 3500000),
    ('CV06', N'Trưởng nhóm', 4000000),
    ('CV07', N'Phó phòng', 6000000),
    ('CV08', N'Trưởng phòng', 8000000);
GO

-- 5. Đổ 100 bản ghi NhanVien (NV01 -> NV100)
;WITH N AS (
    SELECT TOP (100) ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) AS stt
    FROM sys.all_objects a
    CROSS JOIN sys.all_objects b
),
HoList AS (
    SELECT * FROM (VALUES
        (1, N'Nguyễn'), (2, N'Trần'), (3, N'Lê'), (4, N'Phạm'), (5, N'Hoàng'),
        (6, N'Huỳnh'), (7, N'Phan'), (8, N'Vũ'), (9, N'Đặng'), (10, N'Bùi')
    ) AS T(id, ho)
),
DemList AS (
    SELECT * FROM (VALUES
        (1, N'Minh'), (2, N'Thị Lan'), (3, N'Gia'), (4, N'Thanh'), (5, N'Quốc'),
        (6, N'Thị Hương'), (7, N'Đức'), (8, N'Phương'), (9, N'Ngọc'), (10, N'Hoài')
    ) AS T(id, dem)
),
TenList AS (
    SELECT * FROM (VALUES
        (1, N'Anh'), (2, N'Linh'), (3, N'Hùng'), (4, N'Trang'), (5, N'Nam'),
        (6, N'Thảo'), (7, N'Tuấn'), (8, N'Hà'), (9, N'Dũng'), (10, N'Vy'),
        (11, N'Khánh'), (12, N'Mai'), (13, N'Hải'), (14, N'Yến'), (15, N'Long'),
        (16, N'Ngân'), (17, N'Phong'), (18, N'Chi'), (19, N'Việt'), (20, N'Như')
    ) AS T(id, ten)
)
INSERT INTO dbo.NhanVien (
    MaNV, HoTen, GioiTinh, NgaySinh, SDT, CCCD, Email, MaPB, MaCV, TrangThai
)
SELECT
    'NV' + RIGHT('00' + CAST(N.stt AS VARCHAR(3)), 2) AS MaNV,
    H.ho + N' ' + D.dem + N' ' + T.ten AS HoTen,
    CASE WHEN N.stt % 2 = 1 THEN N'Nam' ELSE N'Nữ' END AS GioiTinh,
    DATEADD(DAY, (N.stt * 113) % 4500, '1988-01-01') AS NgaySinh,
    '09' + RIGHT('00000000' + CAST(10000000 + N.stt * 7919 AS VARCHAR(10)), 8) AS SDT,
    RIGHT('000000000000' + CAST(100000000000 + N.stt * 100003 AS VARCHAR(12)), 12) AS CCCD,
    'nv' + RIGHT('00' + CAST(N.stt AS VARCHAR(3)), 2) + '@quanlynhansu.vn' AS Email,
    'PB' + RIGHT('00' + CAST(((N.stt - 1) % 8) + 1 AS VARCHAR(2)), 2) AS MaPB,
    'CV' + RIGHT('00' + CAST(((N.stt - 1) % 8) + 1 AS VARCHAR(2)), 2) AS MaCV,
    CASE WHEN N.stt % 15 = 0 THEN N'Tạm nghỉ' ELSE N'Đang làm việc' END AS TrangThai
FROM N
JOIN HoList H ON H.id = ((N.stt - 1) % 10) + 1
JOIN DemList D ON D.id = (((N.stt - 1) / 3) % 10) + 1
JOIN TenList T ON T.id = ((N.stt - 1) % 20) + 1;
GO

-- 6. Đổ TaiKhoan: giữ ADMIN + NV01 và tạo tài khoản NV02 -> NV100
INSERT INTO dbo.TaiKhoan (TenDangNhap, MatKhau, QuyenHan, MaNV)
VALUES ('ADMIN', '123456', N'Admin', NULL);

INSERT INTO dbo.TaiKhoan (TenDangNhap, MatKhau, QuyenHan, MaNV)
SELECT
    MaNV,
    '123456',
    N'Nhân viên',
    MaNV
FROM dbo.NhanVien;
GO

-- 7. Đổ 100 bản ghi HopDongLaoDong
;WITH N AS (
    SELECT TOP (100) ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) AS stt
    FROM sys.all_objects a
    CROSS JOIN sys.all_objects b
)
INSERT INTO dbo.HopDongLaoDong (
    MaHD, MaNV, LoaiHopDong, NgayKy, NgayHetHan, LuongThoaThuan, TrangThai
)
SELECT
    'HD2026' + RIGHT('000' + CAST(N.stt AS VARCHAR(3)), 3) AS MaHD,
    'NV' + RIGHT('00' + CAST(N.stt AS VARCHAR(3)), 2) AS MaNV,
    CASE
        WHEN N.stt % 3 = 0 THEN N'Hợp đồng không xác định thời hạn'
        WHEN N.stt % 3 = 1 THEN N'Hợp đồng xác định thời hạn (12 tháng)'
        ELSE N'Hợp đồng xác định thời hạn (24 tháng)'
    END AS LoaiHopDong,
    DATEADD(DAY, (N.stt * 3) % 240, '2025-01-01') AS NgayKy,
    CASE
        WHEN N.stt % 3 = 0 THEN NULL
        ELSE DATEADD(YEAR, CASE WHEN N.stt % 3 = 1 THEN 1 ELSE 2 END, DATEADD(DAY, (N.stt * 3) % 240, '2025-01-01'))
    END AS NgayHetHan,
    CAST(9000000 + (N.stt % 16) * 1000000 AS DECIMAL(18, 0)) AS LuongThoaThuan,
    CASE WHEN N.stt % 15 = 0 THEN N'Tạm hoãn' ELSE N'Đang hiệu lực' END AS TrangThai
FROM N;
GO

-- 8. Đổ 100 bản ghi BaoHiem
;WITH N AS (
    SELECT TOP (100) ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) AS stt
    FROM sys.all_objects a
    CROSS JOIN sys.all_objects b
),
BenhVien AS (
    SELECT * FROM (VALUES
        (1, N'Bệnh viện Đa khoa Hà Nội'),
        (2, N'Bệnh viện Bạch Mai'),
        (3, N'Bệnh viện Hữu nghị Việt Đức'),
        (4, N'Bệnh viện E Hà Nội'),
        (5, N'Bệnh viện Thanh Nhàn')
    ) AS B(id, tenbv)
)
INSERT INTO dbo.BaoHiem (
    MaBH, MaNV, SoSoBHXH, SoBHYT, MucDongBH, NoiKhamChuaBenh
)
SELECT
    'BH' + RIGHT('000' + CAST(N.stt AS VARCHAR(3)), 3) AS MaBH,
    'NV' + RIGHT('00' + CAST(N.stt AS VARCHAR(3)), 2) AS MaNV,
    RIGHT('0000000000' + CAST(7900000000 + N.stt * 137 AS VARCHAR(10)), 10) AS SoSoBHXH,
    'DN401' + RIGHT('0000000000' + CAST(1000000000 + N.stt * 911 AS VARCHAR(10)), 10) AS SoBHYT,
    CAST(10.50 AS DECIMAL(5, 2)) AS MucDongBH,
    BV.tenbv
FROM N
JOIN BenhVien BV ON BV.id = ((N.stt - 1) % 5) + 1;
GO

-- 9. Đổ 100 bản ghi ChamCong
;WITH N AS (
    SELECT TOP (100) ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) AS stt
    FROM sys.all_objects a
    CROSS JOIN sys.all_objects b
)
INSERT INTO dbo.ChamCong (
    MaCC, MaNV, Thang, Nam, SoNgayThuong, SoNgayCuoiTuan
)
SELECT
    'CC202611' + RIGHT('000' + CAST(N.stt AS VARCHAR(3)), 3) AS MaCC,
    'NV' + RIGHT('00' + CAST(N.stt AS VARCHAR(3)), 2) AS MaNV,
    11 AS Thang,
    2026 AS Nam,
    CAST(20.0 + (N.stt % 5) * 0.5 AS FLOAT) AS SoNgayThuong,
    CAST((N.stt % 4) * 1.0 AS FLOAT) AS SoNgayCuoiTuan
FROM N;
GO

-- 10. Đổ 100 bản ghi NghiPhep
;WITH N AS (
    SELECT TOP (100) ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) AS stt
    FROM sys.all_objects a
    CROSS JOIN sys.all_objects b
)
INSERT INTO dbo.NghiPhep (
    MaNghiPhep, MaNV, LoaiNghiPhep, TuNgay, DenNgay, LyDo, TrangThaiDuyet
)
SELECT
    'NP2026' + RIGHT('000' + CAST(N.stt AS VARCHAR(3)), 3) AS MaNghiPhep,
    'NV' + RIGHT('00' + CAST(N.stt AS VARCHAR(3)), 2) AS MaNV,
    CASE
        WHEN N.stt % 3 = 0 THEN N'Nghỉ ốm'
        WHEN N.stt % 3 = 1 THEN N'Nghỉ phép năm'
        ELSE N'Nghỉ việc riêng'
    END AS LoaiNghiPhep,
    DATEADD(DAY, (N.stt % 20), '2026-11-01') AS TuNgay,
    DATEADD(DAY, (N.stt % 20) + CASE WHEN N.stt % 4 = 0 THEN 2 ELSE 1 END, '2026-11-01') AS DenNgay,
    N'Đăng ký nghỉ theo quy định công ty' AS LyDo,
    CASE
        WHEN N.stt % 5 = 0 THEN N'Chờ duyệt'
        WHEN N.stt % 7 = 0 THEN N'Từ chối'
        ELSE N'Đã duyệt'
    END AS TrangThaiDuyet
FROM N;
GO

-- 11. Đổ 100 bản ghi KhenThuongKyLuat
;WITH N AS (
    SELECT TOP (100) ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) AS stt
    FROM sys.all_objects a
    CROSS JOIN sys.all_objects b
)
INSERT INTO dbo.KhenThuongKyLuat (
    MaKTKL, MaNV, Loai, SoTien, LyDo, NgayQuyetDinh
)
SELECT
    CASE WHEN N.stt % 4 = 0 THEN 'KL' ELSE 'KT' END + RIGHT('000' + CAST(N.stt AS VARCHAR(3)), 3) AS MaKTKL,
    'NV' + RIGHT('00' + CAST(N.stt AS VARCHAR(3)), 2) AS MaNV,
    CASE WHEN N.stt % 4 = 0 THEN N'Kỷ luật' ELSE N'Khen thưởng' END AS Loai,
    CASE
        WHEN N.stt % 4 = 0 THEN CAST(200000 + (N.stt % 5) * 100000 AS DECIMAL(18, 0))
        ELSE CAST(500000 + (N.stt % 6) * 250000 AS DECIMAL(18, 0))
    END AS SoTien,
    CASE
        WHEN N.stt % 4 = 0 THEN N'Vi phạm giờ giấc / quy định nội bộ'
        ELSE N'Hoàn thành tốt chỉ tiêu công việc tháng'
    END AS LyDo,
    DATEADD(DAY, (N.stt % 25), '2026-11-01') AS NgayQuyetDinh
FROM N;
GO

-- 12. Đổ 100 bản ghi BangLuong
INSERT INTO dbo.BangLuong (
    MaLuong, MaNV, ThangNam, LuongCoBan, TienThuong, TienPhat, KhauTruBH, ThucLinh, GhiChu
)
SELECT
    'L202611' + RIGHT(NV.MaNV, 2) AS MaLuong,
    NV.MaNV,
    '2026-11' AS ThangNam,
    CAST(HD.LuongThoaThuan AS DECIMAL(18, 2)) AS LuongCoBan,
    CASE WHEN KT.Loai = N'Khen thưởng' THEN CAST(KT.SoTien AS DECIMAL(18, 2)) ELSE CAST(0 AS DECIMAL(18, 2)) END AS TienThuong,
    CASE WHEN KT.Loai = N'Kỷ luật' THEN CAST(KT.SoTien AS DECIMAL(18, 2)) ELSE CAST(0 AS DECIMAL(18, 2)) END AS TienPhat,
    ROUND(CAST(HD.LuongThoaThuan AS DECIMAL(18, 2)) * (BH.MucDongBH / 100.0), 2) AS KhauTruBH,
    CAST(HD.LuongThoaThuan AS DECIMAL(18, 2))
        + CASE WHEN KT.Loai = N'Khen thưởng' THEN CAST(KT.SoTien AS DECIMAL(18, 2)) ELSE CAST(0 AS DECIMAL(18, 2)) END
        - CASE WHEN KT.Loai = N'Kỷ luật' THEN CAST(KT.SoTien AS DECIMAL(18, 2)) ELSE CAST(0 AS DECIMAL(18, 2)) END
        - ROUND(CAST(HD.LuongThoaThuan AS DECIMAL(18, 2)) * (BH.MucDongBH / 100.0), 2) AS ThucLinh,
    N'Bảng lương kỳ 2026-11 (' + NV.HoTen + N')' AS GhiChu
FROM dbo.NhanVien NV
JOIN dbo.HopDongLaoDong HD ON HD.MaNV = NV.MaNV
JOIN dbo.BaoHiem BH ON BH.MaNV = NV.MaNV
LEFT JOIN dbo.KhenThuongKyLuat KT ON KT.MaNV = NV.MaNV;
GO

-- 13. Kiểm tra nhanh số lượng bản ghi từng bảng
SELECT 'PhongBan' AS Bang, COUNT(*) AS SoBanGhi FROM dbo.PhongBan
UNION ALL SELECT 'ChucVu', COUNT(*) FROM dbo.ChucVu
UNION ALL SELECT 'CaLamViec', COUNT(*) FROM dbo.CaLamViec
UNION ALL SELECT 'NhanVien', COUNT(*) FROM dbo.NhanVien
UNION ALL SELECT 'TaiKhoan', COUNT(*) FROM dbo.TaiKhoan
UNION ALL SELECT 'HopDongLaoDong', COUNT(*) FROM dbo.HopDongLaoDong
UNION ALL SELECT 'BaoHiem', COUNT(*) FROM dbo.BaoHiem
UNION ALL SELECT 'ChamCong', COUNT(*) FROM dbo.ChamCong
UNION ALL SELECT 'NghiPhep', COUNT(*) FROM dbo.NghiPhep
UNION ALL SELECT 'KhenThuongKyLuat', COUNT(*) FROM dbo.KhenThuongKyLuat
UNION ALL SELECT 'BangLuong', COUNT(*) FROM dbo.BangLuong;
GO
