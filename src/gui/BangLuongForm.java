package gui;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import utils.DBConnection;

public class BangLuongForm extends javax.swing.JFrame {
    private final DecimalFormat moneyFormat = new DecimalFormat("#,##0.##");
    private DefaultTableModel bangLuongModel;
    private boolean dangCapNhatCombo = false;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(BangLuongForm.class.getName());

    
    public BangLuongForm() {
        initComponents();
        initDataBangLuong();
        apDungGiaoDienDongBo();
        ganSuKienTinhLuong();
        ganSuKienCoBan();
        ganSuKienCRUD();
        ganSuKienTimKiemVaLoc();
        ganSuKienChonBang();
    }
    
    private void ganSuKienChonBang() {
        tblBangluong.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                doDuLieuTuBangLenForm();
            }
        });
    }

    private void doDuLieuTuBangLenForm() {
        int row = tblBangluong.getSelectedRow();
        if (row < 0 || bangLuongModel == null) {
            return;
        }

        String maLuong = String.valueOf(bangLuongModel.getValueAt(row, 0));
        String maNV = String.valueOf(bangLuongModel.getValueAt(row, 1));
        String thangNam = String.valueOf(bangLuongModel.getValueAt(row, 2));
        String luongCB = String.valueOf(bangLuongModel.getValueAt(row, 3));
        String thuong = String.valueOf(bangLuongModel.getValueAt(row, 4));
        String phat = String.valueOf(bangLuongModel.getValueAt(row, 5));
        String khauTruBH = String.valueOf(bangLuongModel.getValueAt(row, 6));
        String ghiChu = bangLuongModel.getColumnCount() > 8
                ? String.valueOf(bangLuongModel.getValueAt(row, 8))
                : "";

        txtMaluong.setText(maLuong);
        chonNhanVienTheoMa(maNV);
        txtThangnam.setText(thangNam);
        txtLuongcoban.setText(luongCB);
        txtTienthuong.setText(thuong);
        txtTienphat.setText(phat);
        txtKhautrubh.setText(khauTruBH);
        txtGhichu.setText(ghiChu);
        tinhVaHienThiThucLinh();
    }

    private void chonNhanVienTheoMa(String maNV) {
        if (maNV == null || maNV.trim().isEmpty()) {
            return;
        }
        String target = maNV.trim();
        for (int i = 0; i < cboMaNVluong.getItemCount(); i++) {
            String item = String.valueOf(cboMaNVluong.getItemAt(i));
            if (item.equals(target) || item.startsWith(target + " - ")) {
                cboMaNVluong.setSelectedIndex(i);
                return;
            }
        }
    }

    private String goiYMaLuongMoi() {
        int maxSo = 0;
        if (bangLuongModel != null) {
            for (int i = 0; i < bangLuongModel.getRowCount(); i++) {
                String ma = String.valueOf(bangLuongModel.getValueAt(i, 0)).trim();
                String digits = ma.replaceAll("\\D+", "");
                if (!digits.isEmpty()) {
                    try {
                        maxSo = Math.max(maxSo, Integer.parseInt(digits));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return String.format("L%02d", maxSo + 1);
    }

    private boolean kiemTraDuLieuHopLe() {
        if (!kiemTraThongTinBatBuoc()) {
            return false;
        }

        String thangNam = txtThangnam.getText().trim();
        if (!thangNam.matches("\\d{4}-(0[1-9]|1[0-2])")) {
            JOptionPane.showMessageDialog(this, "Tháng/Năm phải theo định dạng YYYY-MM (ví dụ: 2026-11)!");
            txtThangnam.requestFocus();
            return false;
        }

        javax.swing.JTextField[] cacOChiPhi = {txtLuongcoban, txtTienthuong, txtTienphat, txtKhautrubh};
        String[] tenCacO = {"Lương cơ bản", "Tiền thưởng", "Tiền phạt", "Khấu trừ BH"};
        for (int i = 0; i < cacOChiPhi.length; i++) {
            String raw = cacOChiPhi[i].getText().trim().replace(",", "").replace(" ", "");
            if (raw.isEmpty()) {
                continue;
            }
            try {
                BigDecimal val = new BigDecimal(raw);
                if (val.compareTo(BigDecimal.ZERO) < 0) {
                    JOptionPane.showMessageDialog(this, tenCacO[i] + " không được là số âm!");
                    cacOChiPhi[i].requestFocus();
                    return false;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, tenCacO[i] + " không đúng định dạng số!");
                cacOChiPhi[i].requestFocus();
                return false;
            }
        }
        return true;
    }
    
    private void ganSuKienTimKiemVaLoc() {
        cboLocthang.addActionListener(e -> {
            if (!dangCapNhatCombo) {
                timKiemVaLocBangLuong();
            }
        });

        txtTimkiemluong.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                timKiemVaLocBangLuong();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                timKiemVaLocBangLuong();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                timKiemVaLocBangLuong();
            }
        });
    }

    private void timKiemVaLocBangLuong() {
        if (bangLuongModel == null) {
            return;
        }

        bangLuongModel.setRowCount(0);
        String tuKhoa = txtTimkiemluong.getText().trim();
        Object thangChonObj = cboLocthang.getSelectedItem();
        String thangChon = thangChonObj == null ? "Tất cả" : thangChonObj.toString().trim();

        StringBuilder sql = new StringBuilder(
                "SELECT MaLuong, MaNV, ThangNam, LuongCoBan, TienThuong, TienPhat, KhauTruBH, ThucLinh, GhiChu "
                + "FROM dbo.BangLuong WHERE 1 = 1"
        );

        java.util.List<Object> params = new java.util.ArrayList<>();
        if (!"Tất cả".equalsIgnoreCase(thangChon) && !thangChon.isEmpty()) {
            sql.append(" AND ThangNam = ?");
            params.add(thangChon);
        }
        if (!tuKhoa.isEmpty()) {
            sql.append(" AND (MaLuong LIKE ? OR MaNV LIKE ? OR ISNULL(GhiChu, '') LIKE ?)");
            String pattern = "%" + tuKhoa + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        sql.append(" ORDER BY ThangNam DESC, MaLuong DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bangLuongModel.addRow(new Object[]{
                        rs.getString("MaLuong"),
                        rs.getString("MaNV"),
                        rs.getString("ThangNam"),
                        formatTien(rs.getBigDecimal("LuongCoBan")),
                        formatTien(rs.getBigDecimal("TienThuong")),
                        formatTien(rs.getBigDecimal("TienPhat")),
                        formatTien(rs.getBigDecimal("KhauTruBH")),
                        formatTien(rs.getBigDecimal("ThucLinh")),
                        rs.getString("GhiChu") == null ? "" : rs.getString("GhiChu")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tìm kiếm/lọc bảng lương: " + ex.getMessage());
        }

        lblTongluong.setText("Tổng số bản ghi: " + bangLuongModel.getRowCount());
    }
    
    private void ganSuKienCRUD() {
        btnLammoiluong.addActionListener(e -> lamMoiFormLuong());
        btnThemluong.addActionListener(e -> themPhieuLuong());
        btnSualuong.addActionListener(e -> suaPhieuLuong());
        btnXoaluong.addActionListener(e -> xoaPhieuLuong());
    }

    private void lamMoiFormLuong() {
        txtMaluong.setText(goiYMaLuongMoi());
        if (cboMaNVluong.getItemCount() > 0) {
            cboMaNVluong.setSelectedIndex(0);
        }
        txtThangnam.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM")));
        txtLuongcoban.setText("");
        txtTienthuong.setText("");
        txtTienphat.setText("");
        txtKhautrubh.setText("");
        txtThuclinh.setText("");
        txtGhichu.setText("");
        tblBangluong.clearSelection();
        txtMaluong.requestFocus();
    }

    private boolean kiemTraThongTinBatBuoc() {
        if (txtMaluong.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã lương!");
            txtMaluong.requestFocus();
            return false;
        }
        if (getMaNVChon().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Nhân viên!");
            cboMaNVluong.requestFocus();
            return false;
        }
        if (txtThangnam.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Tháng/Năm!");
            txtThangnam.requestFocus();
            return false;
        }
        return true;
    }

    private void themPhieuLuong() {
        if (!kiemTraDuLieuHopLe()) {
            return;
        }

        tinhVaHienThiThucLinh();
        String maLuong = txtMaluong.getText().trim();
        String maNV = getMaNVChon();
        String thangNam = txtThangnam.getText().trim();
        BigDecimal luongCB = parseTien(txtLuongcoban);
        BigDecimal thuong = parseTien(txtTienthuong);
        BigDecimal phat = parseTien(txtTienphat);
        BigDecimal khauTruBH = parseTien(txtKhautrubh);
        BigDecimal thucLinh = luongCB.add(thuong).subtract(phat).subtract(khauTruBH);
        String ghiChu = txtGhichu.getText().trim();

        String sqlCheckMa = "SELECT 1 FROM dbo.BangLuong WHERE MaLuong = ?";
        String sqlCheckTrungNVThang = "SELECT 1 FROM dbo.BangLuong WHERE MaNV = ? AND ThangNam = ?";
        String sqlInsert = "INSERT INTO dbo.BangLuong "
                + "(MaLuong, MaNV, ThangNam, LuongCoBan, TienThuong, TienPhat, KhauTruBH, ThucLinh, GhiChu) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheckMa)) {
                psCheck.setString(1, maLuong);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Mã lương '" + maLuong + "' đã tồn tại!");
                        txtMaluong.requestFocus();
                        return;
                    }
                }
            }

            try (PreparedStatement psTrung = conn.prepareStatement(sqlCheckTrungNVThang)) {
                psTrung.setString(1, maNV);
                psTrung.setString(2, thangNam);
                try (ResultSet rs = psTrung.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this,
                                "Nhân viên '" + maNV + "' đã có phiếu lương trong kỳ '" + thangNam + "'!");
                        return;
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setString(1, maLuong);
                ps.setString(2, maNV);
                ps.setString(3, thangNam);
                ps.setBigDecimal(4, luongCB);
                ps.setBigDecimal(5, thuong);
                ps.setBigDecimal(6, phat);
                ps.setBigDecimal(7, khauTruBH);
                ps.setBigDecimal(8, thucLinh);
                ps.setString(9, ghiChu.isEmpty() ? null : ghiChu);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Thêm phiếu lương thành công!");
            loadBangLuong();
            loadComboThangNam();
            lamMoiFormLuong();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm phiếu lương: " + ex.getMessage());
        }
    }

    private void suaPhieuLuong() {
        if (!kiemTraDuLieuHopLe()) {
            return;
        }

        String maLuong = txtMaluong.getText().trim();
        tinhVaHienThiThucLinh();
        String maNV = getMaNVChon();
        String thangNam = txtThangnam.getText().trim();
        BigDecimal luongCB = parseTien(txtLuongcoban);
        BigDecimal thuong = parseTien(txtTienthuong);
        BigDecimal phat = parseTien(txtTienphat);
        BigDecimal khauTruBH = parseTien(txtKhautrubh);
        BigDecimal thucLinh = luongCB.add(thuong).subtract(phat).subtract(khauTruBH);
        String ghiChu = txtGhichu.getText().trim();

        String sqlCheckTrung = "SELECT 1 FROM dbo.BangLuong WHERE MaNV = ? AND ThangNam = ? AND MaLuong <> ?";
        String sqlUpdate = "UPDATE dbo.BangLuong SET "
                + "MaNV = ?, ThangNam = ?, LuongCoBan = ?, TienThuong = ?, "
                + "TienPhat = ?, KhauTruBH = ?, ThucLinh = ?, GhiChu = ? "
                + "WHERE MaLuong = ?";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement psTrung = conn.prepareStatement(sqlCheckTrung)) {
                psTrung.setString(1, maNV);
                psTrung.setString(2, thangNam);
                psTrung.setString(3, maLuong);
                try (ResultSet rs = psTrung.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this,
                                "Nhân viên '" + maNV + "' đã có một phiếu lương khác trong kỳ '" + thangNam + "'!");
                        return;
                    }
                }
            }

            int affected;
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setString(1, maNV);
                ps.setString(2, thangNam);
                ps.setBigDecimal(3, luongCB);
                ps.setBigDecimal(4, thuong);
                ps.setBigDecimal(5, phat);
                ps.setBigDecimal(6, khauTruBH);
                ps.setBigDecimal(7, thucLinh);
                ps.setString(8, ghiChu.isEmpty() ? null : ghiChu);
                ps.setString(9, maLuong);
                affected = ps.executeUpdate();
            }

            if (affected == 0) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phiếu lương có mã '" + maLuong + "' để sửa!");
                return;
            }

            JOptionPane.showMessageDialog(this, "Cập nhật phiếu lương thành công!");
            loadBangLuong();
            loadComboThangNam();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật phiếu lương: " + ex.getMessage());
        }
    }
    private void xoaPhieuLuong() {
        String maLuong = txtMaluong.getText().trim();
        if (maLuong.isEmpty()) {
            int row = tblBangluong.getSelectedRow();
            if (row >= 0) {
                maLuong = String.valueOf(bangLuongModel.getValueAt(row, 0)).trim();
            }
        }
        if (maLuong.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng hoặc nhập Mã lương cần xóa!");
            return;
        }

        int chon = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa phiếu lương '" + maLuong + "' không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }

        String sqlDelete = "DELETE FROM dbo.BangLuong WHERE MaLuong = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlDelete)) {
            ps.setString(1, maLuong);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phiếu lương '" + maLuong + "' để xóa!");
                return;
            }

            JOptionPane.showMessageDialog(this, "Xóa phiếu lương thành công!");
            loadBangLuong();
            loadComboThangNam();
            lamMoiFormLuong();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi xóa phiếu lương: " + ex.getMessage());
        }
    }
    
    private void ganSuKienTinhLuong() {
        btnTinhluong.addActionListener(e -> tinhLuongTuDong());

        javax.swing.event.DocumentListener autoCalcListener = new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                tinhVaHienThiThucLinh();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                tinhVaHienThiThucLinh();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                tinhVaHienThiThucLinh();
            }
        };

        txtLuongcoban.getDocument().addDocumentListener(autoCalcListener);
        txtTienthuong.getDocument().addDocumentListener(autoCalcListener);
        txtTienphat.getDocument().addDocumentListener(autoCalcListener);
        txtKhautrubh.getDocument().addDocumentListener(autoCalcListener);
    }

    private String getMaNVChon() {
        Object item = cboMaNVluong.getSelectedItem();
        if (item == null) {
            return "";
        }
        String text = item.toString().trim();
        int idx = text.indexOf(" - ");
        return idx >= 0 ? text.substring(0, idx).trim() : text;
    }

    private BigDecimal parseTien(javax.swing.JTextField txt) {
        String raw = txt.getText().trim().replace(",", "").replace(" ", "");
        if (raw.isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(raw);
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private void tinhVaHienThiThucLinh() {
        BigDecimal luongCB = parseTien(txtLuongcoban);
        BigDecimal thuong = parseTien(txtTienthuong);
        BigDecimal phat = parseTien(txtTienphat);
        BigDecimal khauTruBH = parseTien(txtKhautrubh);

        BigDecimal thucLinh = luongCB.add(thuong).subtract(phat).subtract(khauTruBH);
        txtThuclinh.setText(formatTien(thucLinh));
    }

    
    private boolean tonTaiBang(Connection conn, String tenBang) throws SQLException {
        String sql = "SELECT 1 FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenBang);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    

    private void tinhLuongTuDong() {
        String maNV = getMaNVChon();
        String thangNam = txtThangnam.getText().trim();

        if (maNV.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên trước khi tính lương!");
            return;
        }

        BigDecimal luongCB = parseTien(txtLuongcoban);
        BigDecimal thuong = BigDecimal.ZERO;
        BigDecimal phat = BigDecimal.ZERO;
        BigDecimal khauTruBH = BigDecimal.ZERO;

        int[] namThang = tachNamThang(thangNam);

        try (Connection conn = DBConnection.getConnection()) {
            // 1. Nếu chưa nhập lương cơ bản, lấy lương cơ bản gần nhất của nhân viên trong BangLuong
            if (luongCB.compareTo(BigDecimal.ZERO) == 0) {
                String sqlLuongCu = "SELECT TOP 1 LuongCoBan FROM dbo.BangLuong WHERE MaNV = ? ORDER BY ThangNam DESC, MaLuong DESC";
                try (PreparedStatement ps = conn.prepareStatement(sqlLuongCu)) {
                    ps.setString(1, maNV);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getBigDecimal("LuongCoBan") != null) {
                            luongCB = rs.getBigDecimal("LuongCoBan");
                        }
                    }
                }
            }

            // 2. Lấy tiền thưởng & tiền phạt từ KhenThuongKyLuat theo MaNV và tháng/năm của NgayQuyetDinh
            if (tonTaiBang(conn, "KhenThuongKyLuat")) {
                thuong = layTienKTKLTheoLoai(conn, maNV, namThang, true);
                phat = layTienKTKLTheoLoai(conn, maNV, namThang, false);
            }

            // 3. Lấy mức đóng bảo hiểm từ BaoHiem theo MaNV
            if (tonTaiBang(conn, "BaoHiem")) {
                khauTruBH = layKhauTruBaoHiem(conn, maNV, luongCB);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không thể tổng hợp dữ liệu tự động: " + ex.getMessage());
        }

        txtLuongcoban.setText(formatTien(luongCB));
        txtTienthuong.setText(formatTien(thuong));
        txtTienphat.setText(formatTien(phat));
        txtKhautrubh.setText(formatTien(khauTruBH));
        tinhVaHienThiThucLinh();
    }

    private int[] tachNamThang(String thangNam) {
        if (thangNam == null || thangNam.trim().isEmpty()) {
            return null;
        }
        String s = thangNam.trim();
        // Hỗ trợ cả dạng "2026-11" / "2026/11" lẫn "11/2026" / "11-2026"
        String[] parts = s.split("[-/]");
        if (parts.length >= 2) {
            try {
                int p0 = Integer.parseInt(parts[0].trim());
                int p1 = Integer.parseInt(parts[1].trim());
                if (p0 > 31) {
                    return new int[]{p0, p1};
                }
                if (p1 > 31) {
                    return new int[]{p1, p0};
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }

    private BigDecimal layTienKTKLTheoLoai(Connection conn, String maNV, int[] namThang, boolean isThuong) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT Loai, SoTien, NgayQuyetDinh FROM dbo.KhenThuongKyLuat WHERE MaNV = ?"
        );
        if (namThang != null) {
            sql.append(" AND YEAR(NgayQuyetDinh) = ? AND MONTH(NgayQuyetDinh) = ?");
        }

        BigDecimal tong = BigDecimal.ZERO;
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, maNV);
            if (namThang != null) {
                ps.setInt(2, namThang[0]);
                ps.setInt(3, namThang[1]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String loai = rs.getString("Loai");
                    String low = loai == null ? "" : loai.trim().toLowerCase();
                    boolean khopThuong = low.contains("thưởng") || low.contains("thuong") || low.contains("khen");
                    boolean khopPhat = low.contains("phạt") || low.contains("phat") || low.contains("kỷ luật") || low.contains("ky luat");

                    if (isThuong && !khopThuong) {
                        continue;
                    }
                    if (!isThuong && !khopPhat) {
                        continue;
                    }

                    BigDecimal soTien = rs.getBigDecimal("SoTien");
                    if (soTien != null) {
                        tong = tong.add(soTien.abs());
                    }
                }
            }
        }
        return tong;
    }

    

    private BigDecimal layKhauTruBaoHiem(Connection conn, String maNV, BigDecimal luongCB) {
        String sql = "SELECT TOP 1 MucDongBH FROM dbo.BaoHiem WHERE MaNV = ? ORDER BY MaBH DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getBigDecimal("MucDongBH") != null) {
                    BigDecimal mucDong = rs.getBigDecimal("MucDongBH");
                    // Nếu MucDongBH là % (vd: 10.5) và có lương cơ bản thì nhân theo lương cơ bản; nếu đã là số tiền lớn thì lấy trực tiếp
                    if (mucDong.compareTo(BigDecimal.valueOf(100)) <= 0 && luongCB.compareTo(BigDecimal.ZERO) > 0) {
                        return luongCB.multiply(mucDong)
                                .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
                    }
                    return mucDong;
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi lấy mức đóng bảo hiểm: " + ex.getMessage());
        }
        return BigDecimal.ZERO;
    }
    
    private void apDungGiaoDienDongBo() {
        setTitle("Quản lý bảng lương");
        java.awt.Color nenXamNhe = new java.awt.Color(226, 230, 236);
        java.awt.Color chuXanhDam = new java.awt.Color(0, 0, 102);

        getContentPane().setBackground(nenXamNhe);
        pnlHeader.setBackground(nenXamNhe);
        pnlDanhsachluong.setBackground(nenXamNhe);
        pnlThongtinluong.setBackground(nenXamNhe);
        lblTongluong.setForeground(new java.awt.Color(40, 45, 55));

        // Căn giữa tiêu đề chính trong pnlHeader
        int xTieude = Math.max(20, (pnlHeader.getWidth() - lblTieude.getPreferredSize().width) / 2);
        lblTieude.setForeground(chuXanhDam);
        lblTieude.setLocation(xTieude, lblTieude.getY());

        // Làm mềm font nhãn thường (Plain 13) để đỡ nặng chữ
        javax.swing.JLabel[] cacNhanThuong = {
            lblMaluong, txtNhanvienluong, lblThangnam, lblLuongcoban,
            lblTienthuong, lblTienphat, lblKhautrubh, lblGhichu,
            lblTimkiemluong, lblLocthang
        };
        for (javax.swing.JLabel lbl : cacNhanThuong) {
            lbl.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
            lbl.setForeground(new java.awt.Color(35, 40, 48));
        }
        lblThuclinh.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        lblThuclinh.setForeground(chuXanhDam);

        // Giữ nút đồng bộ kiểu Swing nhẹ nhàng, dễ nhìn
        javax.swing.JButton[] tatCaNut = {
            btnTinhluong, btnThemluong, btnSualuong, btnXoaluong, btnLammoiluong
        };
        for (javax.swing.JButton btn : tatCaNut) {
            btn.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
            btn.setForeground(new java.awt.Color(20, 25, 35));
            btn.setFocusPainted(false);
            btnTinhluong.setForeground(java.awt.Color.WHITE);
        }

        // Bảng: bật thanh cuộn ngang khi cần để tên cột không bị cắt cụt
        tblBangluong.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        int[] doRongCot = {95, 75, 85, 105, 95, 90, 95, 105, 130};
        for (int i = 0; i < Math.min(doRongCot.length, tblBangluong.getColumnCount()); i++) {
            tblBangluong.getColumnModel().getColumn(i).setPreferredWidth(doRongCot[i]);
        }

        txtThuclinh.setBackground(new java.awt.Color(235, 238, 243));
        txtThuclinh.setForeground(chuXanhDam);
    }
    
    
    private void initDataBangLuong() {
        bangLuongModel = new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "Mã lương", "Mã NV", "Tháng/Năm", "Lương cơ bản",
                    "Tiền thưởng", "Tiền phạt", "Khấu trừ BH", "Thực lĩnh", "Ghi chú"
                }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBangluong.setModel(bangLuongModel);

        if (txtThangnam.getText().trim().isEmpty()) {
            txtThangnam.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM")));
        }

        loadComboNhanVien();
        loadComboThangNam();
        loadBangLuong();
        ganSuKienCoBan();
    }

    private void loadComboNhanVien() {
        cboMaNVluong.removeAllItems();
        String sql = "SELECT * FROM dbo.NhanVien";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            String maCol = null;
            String tenCol = null;
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                String col = meta.getColumnLabel(i);
                if (col.equalsIgnoreCase("MaNV")) {
                    maCol = col;
                } else if (col.equalsIgnoreCase("HoTen") || col.equalsIgnoreCase("TenNV")
                        || col.toLowerCase().contains("ten")) {
                    if (tenCol == null) {
                        tenCol = col;
                    }
                }
            }

            while (rs.next()) {
                String maNV = maCol != null ? String.valueOf(rs.getObject(maCol)).trim() : "";
                String tenNV = tenCol != null && rs.getObject(tenCol) != null
                        ? String.valueOf(rs.getObject(tenCol)).trim() : "";
                if (!maNV.isEmpty()) {
                    cboMaNVluong.addItem(tenNV.isEmpty() ? maNV : maNV + " - " + tenNV);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách nhân viên: " + ex.getMessage());
        }
    }

    private void loadComboThangNam() {
        dangCapNhatCombo = true;
        String thangHienTai = txtThangnam.getText().trim();
        Set<String> dsThang = new LinkedHashSet<>();

        String sql = "SELECT DISTINCT ThangNam FROM dbo.BangLuong ORDER BY ThangNam DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String tn = rs.getString("ThangNam");
                if (tn != null && !tn.trim().isEmpty()) {
                    dsThang.add(tn.trim());
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách tháng/năm: " + ex.getMessage());
        }

        if (!thangHienTai.isEmpty()) {
            dsThang.add(thangHienTai);
        }

        cboLocthang.removeAllItems();
        cboLocthang.addItem("Tất cả");
        for (String tn : dsThang) {
            cboLocthang.addItem(tn);
        }
        cboLocthang.setSelectedItem("Tất cả");
        dangCapNhatCombo = false;
    }

    private void loadBangLuong() {
        bangLuongModel.setRowCount(0);
        String sql = "SELECT MaLuong, MaNV, ThangNam, LuongCoBan, TienThuong, TienPhat, KhauTruBH, ThucLinh, GhiChu "
                + "FROM dbo.BangLuong ORDER BY ThangNam DESC, MaLuong DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                bangLuongModel.addRow(new Object[]{
                    rs.getString("MaLuong"),
                    rs.getString("MaNV"),
                    rs.getString("ThangNam"),
                    formatTien(rs.getBigDecimal("LuongCoBan")),
                    formatTien(rs.getBigDecimal("TienThuong")),
                    formatTien(rs.getBigDecimal("TienPhat")),
                    formatTien(rs.getBigDecimal("KhauTruBH")),
                    formatTien(rs.getBigDecimal("ThucLinh")),
                    rs.getString("GhiChu") == null ? "" : rs.getString("GhiChu")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải bảng lương: " + ex.getMessage());
        }

        lblTongluong.setText("Tổng số bản ghi: " + bangLuongModel.getRowCount());
    }

    private String formatTien(BigDecimal val) {
        return moneyFormat.format(val == null ? BigDecimal.ZERO : val);
    }

    private void ganSuKienCoBan() {
        tblBangluong.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tblBangluong.getSelectedRow();
                if (row >= 0) {
                    txtMaluong.setText(String.valueOf(bangLuongModel.getValueAt(row, 0)));
                    chonNhanVienTheoMa(String.valueOf(bangLuongModel.getValueAt(row, 1)));
                    txtThangnam.setText(String.valueOf(bangLuongModel.getValueAt(row, 2)));
                    txtLuongcoban.setText(String.valueOf(bangLuongModel.getValueAt(row, 3)));
                    txtTienthuong.setText(String.valueOf(bangLuongModel.getValueAt(row, 4)));
                    txtTienphat.setText(String.valueOf(bangLuongModel.getValueAt(row, 5)));
                    txtKhautrubh.setText(String.valueOf(bangLuongModel.getValueAt(row, 6)));
                    txtThuclinh.setText(String.valueOf(bangLuongModel.getValueAt(row, 7)));
                    txtGhichu.setText(String.valueOf(bangLuongModel.getValueAt(row, 8)));
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTieude = new javax.swing.JLabel();
        pnlThongtinluong = new javax.swing.JPanel();
        lblMaluong = new javax.swing.JLabel();
        txtMaluong = new javax.swing.JTextField();
        txtNhanvienluong = new javax.swing.JLabel();
        cboMaNVluong = new javax.swing.JComboBox<>();
        lblThangnam = new javax.swing.JLabel();
        txtThangnam = new javax.swing.JTextField();
        lblLuongcoban = new javax.swing.JLabel();
        txtLuongcoban = new javax.swing.JTextField();
        lblTienphat = new javax.swing.JLabel();
        lblTienthuong = new javax.swing.JLabel();
        txtTienphat = new javax.swing.JTextField();
        txtTienthuong = new javax.swing.JTextField();
        lblThuclinh = new javax.swing.JLabel();
        lblGhichu = new javax.swing.JLabel();
        lblKhautrubh = new javax.swing.JLabel();
        txtThuclinh = new javax.swing.JTextField();
        txtGhichu = new javax.swing.JTextField();
        txtKhautrubh = new javax.swing.JTextField();
        btnTinhluong = new javax.swing.JButton();
        btnThemluong = new javax.swing.JButton();
        btnSualuong = new javax.swing.JButton();
        btnXoaluong = new javax.swing.JButton();
        btnLammoiluong = new javax.swing.JButton();
        pnlDanhsachluong = new javax.swing.JPanel();
        lblTimkiemluong = new javax.swing.JLabel();
        txtTimkiemluong = new javax.swing.JTextField();
        lblLocthang = new javax.swing.JLabel();
        cboLocthang = new javax.swing.JComboBox<>();
        scrDanhsachluong = new javax.swing.JScrollPane();
        tblBangluong = new javax.swing.JTable();
        lblTongluong = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(203, 213, 225)));
        pnlHeader.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTieude.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTieude.setForeground(new java.awt.Color(0, 0, 102));
        lblTieude.setText("QUẢN LÝ BẢNG LƯƠNG");
        pnlHeader.add(lblTieude, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 20, -1, -1));

        getContentPane().add(pnlHeader, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 1160, 64));

        pnlThongtinluong.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin phiếu lương", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlThongtinluong.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblMaluong.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMaluong.setText("Mã lương:");
        pnlThongtinluong.add(lblMaluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 38, 115, 26));

        txtMaluong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinluong.add(txtMaluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 37, 270, 28));

        txtNhanvienluong.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        txtNhanvienluong.setText("Nhân viên:");
        pnlThongtinluong.add(txtNhanvienluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 78, 115, 26));

        cboMaNVluong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinluong.add(cboMaNVluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 77, 270, 28));

        lblThangnam.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblThangnam.setText("Tháng/Năm:");
        pnlThongtinluong.add(lblThangnam, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 118, 115, 26));

        txtThangnam.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinluong.add(txtThangnam, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 117, 270, 28));

        lblLuongcoban.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblLuongcoban.setText("Lương cơ bản:");
        pnlThongtinluong.add(lblLuongcoban, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 158, 115, 26));

        txtLuongcoban.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinluong.add(txtLuongcoban, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 157, 270, 28));

        lblTienphat.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTienphat.setText("Tiền phạt:");
        pnlThongtinluong.add(lblTienphat, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 238, 115, 26));

        lblTienthuong.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTienthuong.setText("Tiền thưởng:");
        pnlThongtinluong.add(lblTienthuong, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 198, 115, 26));

        txtTienphat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinluong.add(txtTienphat, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 237, 270, 28));

        txtTienthuong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinluong.add(txtTienthuong, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 197, 270, 28));

        lblThuclinh.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblThuclinh.setText("Thực lĩnh:");
        pnlThongtinluong.add(lblThuclinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 319, 115, 26));

        lblGhichu.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblGhichu.setText("Ghi chú:");
        pnlThongtinluong.add(lblGhichu, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 360, 115, 26));

        lblKhautrubh.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblKhautrubh.setText("Khấu trừ BH:");
        pnlThongtinluong.add(lblKhautrubh, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 278, 115, 26));

        txtThuclinh.setEditable(false);
        txtThuclinh.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        pnlThongtinluong.add(txtThuclinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 318, 270, 28));

        txtGhichu.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtGhichu.addActionListener(this::txtGhichuActionPerformed);
        pnlThongtinluong.add(txtGhichu, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 359, 270, 28));

        txtKhautrubh.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinluong.add(txtKhautrubh, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 277, 270, 28));

        btnTinhluong.setBackground(new java.awt.Color(0, 0, 102));
        btnTinhluong.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTinhluong.setForeground(new java.awt.Color(255, 255, 255));
        btnTinhluong.setText("Tính Lương Tự Động");
        pnlThongtinluong.add(btnTinhluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 415, 390, 34));

        btnThemluong.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnThemluong.setText("Thêm");
        pnlThongtinluong.add(btnThemluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 462, 122, 34));

        btnSualuong.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSualuong.setText("Sửa");
        pnlThongtinluong.add(btnSualuong, new org.netbeans.lib.awtextra.AbsoluteConstraints(154, 462, 122, 34));

        btnXoaluong.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnXoaluong.setText("Xóa");
        pnlThongtinluong.add(btnXoaluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(288, 462, 122, 34));

        btnLammoiluong.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLammoiluong.setText("Làm mới");
        pnlThongtinluong.add(btnLammoiluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 508, 390, 34));

        getContentPane().add(pnlThongtinluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 76, 435, 615));

        pnlDanhsachluong.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Danh sách bảng lương", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlDanhsachluong.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTimkiemluong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTimkiemluong.setText("Tìm kiếm:");
        pnlDanhsachluong.add(lblTimkiemluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 38, 75, 26));

        txtTimkiemluong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlDanhsachluong.add(txtTimkiemluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(98, 37, 315, 28));

        lblLocthang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblLocthang.setText("Tháng/Năm:");
        pnlDanhsachluong.add(lblLocthang, new org.netbeans.lib.awtextra.AbsoluteConstraints(428, 38, 82, 26));

        cboLocthang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlDanhsachluong.add(cboLocthang, new org.netbeans.lib.awtextra.AbsoluteConstraints(512, 37, 153, 28));

        tblBangluong.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblBangluong.setRowHeight(26);
        scrDanhsachluong.setViewportView(tblBangluong);

        pnlDanhsachluong.add(scrDanhsachluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 78, 645, 492));

        lblTongluong.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTongluong.setText("Tổng số bản ghi: 0");
        pnlDanhsachluong.add(lblTongluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 578, 300, 26));

        getContentPane().add(pnlDanhsachluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 76, 685, 615));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtGhichuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtGhichuActionPerformed
        
    }//GEN-LAST:event_txtGhichuActionPerformed

    public static void main(String args[]) {        
        java.awt.EventQueue.invokeLater(() -> new BangLuongForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLammoiluong;
    private javax.swing.JButton btnSualuong;
    private javax.swing.JButton btnThemluong;
    private javax.swing.JButton btnTinhluong;
    private javax.swing.JButton btnXoaluong;
    private javax.swing.JComboBox<String> cboLocthang;
    private javax.swing.JComboBox<String> cboMaNVluong;
    private javax.swing.JLabel lblGhichu;
    private javax.swing.JLabel lblKhautrubh;
    private javax.swing.JLabel lblLocthang;
    private javax.swing.JLabel lblLuongcoban;
    private javax.swing.JLabel lblMaluong;
    private javax.swing.JLabel lblThangnam;
    private javax.swing.JLabel lblThuclinh;
    private javax.swing.JLabel lblTienphat;
    private javax.swing.JLabel lblTienthuong;
    private javax.swing.JLabel lblTieude;
    private javax.swing.JLabel lblTimkiemluong;
    private javax.swing.JLabel lblTongluong;
    private javax.swing.JPanel pnlDanhsachluong;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlThongtinluong;
    private javax.swing.JScrollPane scrDanhsachluong;
    private javax.swing.JTable tblBangluong;
    private javax.swing.JTextField txtGhichu;
    private javax.swing.JTextField txtKhautrubh;
    private javax.swing.JTextField txtLuongcoban;
    private javax.swing.JTextField txtMaluong;
    private javax.swing.JLabel txtNhanvienluong;
    private javax.swing.JTextField txtThangnam;
    private javax.swing.JTextField txtThuclinh;
    private javax.swing.JTextField txtTienphat;
    private javax.swing.JTextField txtTienthuong;
    private javax.swing.JTextField txtTimkiemluong;
    // End of variables declaration//GEN-END:variables
}









