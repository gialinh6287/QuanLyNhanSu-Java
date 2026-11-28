package gui;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import utils.DBConnection;
import java.awt.Font;

public class CheDoPhucLoiForm extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(CheDoPhucLoiForm.class.getName());
    private DefaultTableModel modelBH;
    private DefaultTableModel modelKTKL;
    private final DecimalFormat dfTien = new DecimalFormat("#,##0");
    private javax.swing.Timer timerTimBH;
    private javax.swing.Timer timerTimKTKL;
    
    public CheDoPhucLoiForm() {
        initComponents();
        khoiTaoBangCheDo();
        loadDanhSachNhanVien();
        loadDuLieuBaoHiem();
        loadDuLieuKTKL();
        tblBaohiem.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                chonDongBaoHiem();
            }
        });
        
        tblKTKL.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                chonDongKTKL();
            }
        });

        btnLammoiBH.addActionListener(evt -> lamMoiBaoHiem());
        btnLammoiKTKL.addActionListener(evt -> lamMoiKTKL());
        btnThemBH.addActionListener(evt -> themBaoHiem());
        btnSuaBH.addActionListener(evt -> suaBaoHiem());
        btnThemKTKL.addActionListener(evt -> themKTKL());
        btnSuaKTKL.addActionListener(evt -> suaKTKL());
        
        btnXoaKTKL.addActionListener(evt -> xoaKTKL());

        cboLocloaiKTKL.addActionListener(evt -> locVaTimKiemKTKL());

        timerTimBH = new javax.swing.Timer(250, evt -> timKiemBaoHiem());
        timerTimBH.setRepeats(false);

        txtTimkiemBH.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void restartTimer() {
                timerTimBH.restart();
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                restartTimer();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                restartTimer();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                restartTimer();
            }
        });

        timerTimKTKL = new javax.swing.Timer(250, evt -> locVaTimKiemKTKL());
        timerTimKTKL.setRepeats(false);

        txtTimkiemKTKL.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void restartTimer() {
                timerTimKTKL.restart();
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                restartTimer();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                restartTimer();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                restartTimer();
            }
       
        });
        
    }
   
    
    private void xoaKTKL() {
        String maKTKL = txtMaKTKL.getText().trim();
        if (maKTKL.isEmpty()) {
            int viewRow = tblKTKL.getSelectedRow();
            if (viewRow >= 0) {
                int modelRow = tblKTKL.convertRowIndexToModel(viewRow);
                maKTKL = String.valueOf(modelKTKL.getValueAt(modelRow, 0)).trim();
            }
        }

        if (maKTKL.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một quyết định khen thưởng - kỷ luật cần xóa!",
                    "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa quyết định [" + maKTKL + "] không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM KhenThuongKyLuat WHERE MaKTKL = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maKTKL);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Xóa quyết định thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
                lamMoiKTKL();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy quyết định có mã: " + maKTKL,
                        "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi xóa quyết định: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void locVaTimKiemKTKL() {
        String keyword = txtTimkiemKTKL.getText().trim();
        Object loaiLocObj = cboLocloaiKTKL.getSelectedItem();
        String loaiLoc = loaiLocObj == null ? "Tất cả" : loaiLocObj.toString().trim();

        modelKTKL.setRowCount(0);

        String sql = "SELECT MaKTKL, MaNV, Loai, SoTien, NgayQuyetDinh, LyDo "
                + "FROM KhenThuongKyLuat "
                + "WHERE (? = N'Tất cả' OR ? = N'' OR LTRIM(RTRIM(Loai)) = LTRIM(RTRIM(?))) "
                + "  AND (? = N'' "
                + "       OR LTRIM(RTRIM(MaKTKL)) LIKE ? "
                + "       OR LTRIM(RTRIM(MaNV)) LIKE ? "
                + "       OR LTRIM(RTRIM(Loai)) LIKE ? "
                + "       OR CAST(SoTien AS VARCHAR(30)) LIKE ? "
                + "       OR CONVERT(VARCHAR(10), NgayQuyetDinh, 23) LIKE ? "
                + "       OR LyDo LIKE ?) "
                + "ORDER BY NgayQuyetDinh DESC, MaKTKL DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String likeVal = "%" + keyword + "%";
            ps.setString(1, loaiLoc);
            ps.setString(2, loaiLoc);
            ps.setString(3, loaiLoc);
            ps.setString(4, keyword);
            ps.setString(5, likeVal);
            ps.setString(6, likeVal);
            ps.setString(7, likeVal);
            ps.setString(8, likeVal);
            ps.setString(9, likeVal);
            ps.setString(10, likeVal);

            try (ResultSet rs = ps.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    modelKTKL.addRow(new Object[]{
                        rs.getString("MaKTKL").trim(),
                        rs.getString("MaNV").trim(),
                        rs.getString("Loai").trim(),
                        dfTien.format(rs.getBigDecimal("SoTien")),
                        String.valueOf(rs.getDate("NgayQuyetDinh")),
                        rs.getString("LyDo")
                    });
                    count++;
                }
                lblTongKTKL.setText("Tổng số quyết định: " + count);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi lọc/tìm kiếm khen thưởng - kỷ luật: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    
    
    private void themKTKL() {
        String maKTKL = txtMaKTKL.getText().trim();
        String maNV = layMaNVTuCombo(cboMaNVKTKL);
        Object loaiObj = cboLoaiKTKL.getSelectedItem();
        String loai = loaiObj == null ? "" : loaiObj.toString().trim();
        String soTienStr = txtSotienKTKL.getText().trim().replace(",", "").replace(" ", "");
        String ngayQDStr = txtNgayQDKTKL.getText().trim();
        String lyDo = txtLydoKTKL.getText().trim();

        if (maKTKL.isEmpty() || maNV.isEmpty() || loai.isEmpty() || soTienStr.isEmpty() || ngayQDStr.isEmpty() || lyDo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin quyết định khen thưởng - kỷ luật!",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.math.BigDecimal soTien;
        try {
            soTien = new java.math.BigDecimal(soTienStr);
            if (soTien.compareTo(java.math.BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Số tiền phải lớn hơn 0!",
                        "Giá trị không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số tiền phải là số hợp lệ (ví dụ: 1000000)!",
                    "Sai định dạng", JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.sql.Date ngayQD;
        try {
            ngayQD = java.sql.Date.valueOf(ngayQDStr);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Ngày quyết định phải đúng định dạng yyyy-MM-dd (ví dụ: 2026-11-27)!",
                    "Sai định dạng ngày", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sqlCheck = "SELECT COUNT(*) FROM KhenThuongKyLuat WHERE MaKTKL = ?";
        String sqlInsert = "INSERT INTO KhenThuongKyLuat (MaKTKL, MaNV, Loai, SoTien, LyDo, NgayQuyetDinh) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                psCheck.setString(1, maKTKL);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this, "Mã quyết định [" + maKTKL + "] đã tồn tại!",
                                "Trùng mã", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {
                psInsert.setString(1, maKTKL);
                psInsert.setString(2, maNV);
                psInsert.setString(3, loai);
                psInsert.setBigDecimal(4, soTien);
                psInsert.setString(5, lyDo);
                psInsert.setDate(6, ngayQD);
                psInsert.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Thêm quyết định khen thưởng - kỷ luật thành công!",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
            lamMoiKTKL();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm quyết định: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaKTKL() {
        String maKTKL = txtMaKTKL.getText().trim();
        if (maKTKL.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một quyết định trên bảng để sửa!",
                    "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maNV = layMaNVTuCombo(cboMaNVKTKL);
        Object loaiObj = cboLoaiKTKL.getSelectedItem();
        String loai = loaiObj == null ? "" : loaiObj.toString().trim();
        String soTienStr = txtSotienKTKL.getText().trim().replace(",", "").replace(" ", "");
        String ngayQDStr = txtNgayQDKTKL.getText().trim();
        String lyDo = txtLydoKTKL.getText().trim();

        if (maNV.isEmpty() || loai.isEmpty() || soTienStr.isEmpty() || ngayQDStr.isEmpty() || lyDo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin quyết định khen thưởng - kỷ luật!",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.math.BigDecimal soTien;
        try {
            soTien = new java.math.BigDecimal(soTienStr);
            if (soTien.compareTo(java.math.BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Số tiền phải lớn hơn 0!",
                        "Giá trị không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số tiền phải là số hợp lệ (ví dụ: 1000000)!",
                    "Sai định dạng", JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.sql.Date ngayQD;
        try {
            ngayQD = java.sql.Date.valueOf(ngayQDStr);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Ngày quyết định phải đúng định dạng yyyy-MM-dd (ví dụ: 2026-11-27)!",
                    "Sai định dạng ngày", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sqlUpdate = "UPDATE KhenThuongKyLuat SET MaNV = ?, Loai = ?, SoTien = ?, LyDo = ?, NgayQuyetDinh = ? WHERE MaKTKL = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {

            psUpdate.setString(1, maNV);
            psUpdate.setString(2, loai);
            psUpdate.setBigDecimal(3, soTien);
            psUpdate.setString(4, lyDo);
            psUpdate.setDate(5, ngayQD);
            psUpdate.setString(6, maKTKL);

            int rows = psUpdate.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Cập nhật quyết định thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
                lamMoiKTKL();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy quyết định có mã: " + maKTKL,
                        "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật quyết định: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    private void xoaBaoHiem() {
        String maBH = txtMaBH.getText().trim();
        if (maBH.isEmpty()) {
            int viewRow = tblBaohiem.getSelectedRow();
            if (viewRow >= 0) {
                int modelRow = tblBaohiem.convertRowIndexToModel(viewRow);
                maBH = String.valueOf(modelBH.getValueAt(modelRow, 0)).trim();
            }
        }

        if (maBH.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hồ sơ bảo hiểm cần xóa!",
                    "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa hồ sơ bảo hiểm có mã [" + maBH + "] không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM BaoHiem WHERE MaBH = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maBH);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Xóa hồ sơ bảo hiểm thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
                lamMoiBaoHiem();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy hồ sơ bảo hiểm có mã: " + maBH,
                        "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi xóa bảo hiểm: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void timKiemBaoHiem() {
        String keyword = txtTimkiemBH.getText().trim();
        modelBH.setRowCount(0);

        String sql = "SELECT MaBH, MaNV, SoSoBHXH, SoBHYT, MucDongBH, NoiKhamChuaBenh "
                + "FROM BaoHiem "
                + "WHERE ? = '' "
                + "   OR MaBH LIKE ? "
                + "   OR MaNV LIKE ? "
                + "   OR SoSoBHXH LIKE ? "
                + "   OR SoBHYT LIKE ? "
                + "   OR CAST(MucDongBH AS VARCHAR(20)) LIKE ? "
                + "   OR NoiKhamChuaBenh LIKE ? "
                + "ORDER BY MaBH";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String likeVal = "%" + keyword + "%";
            ps.setString(1, keyword);
            ps.setString(2, likeVal);
            ps.setString(3, likeVal);
            ps.setString(4, likeVal);
            ps.setString(5, likeVal);
            ps.setString(6, likeVal);
            ps.setString(7, likeVal);

            try (ResultSet rs = ps.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    modelBH.addRow(new Object[]{
                        rs.getString("MaBH"),
                        rs.getString("MaNV"),
                        rs.getString("SoSoBHXH"),
                        rs.getString("SoBHYT"),
                        rs.getBigDecimal("MucDongBH").stripTrailingZeros().toPlainString(),
                        rs.getString("NoiKhamChuaBenh")
                    });
                    count++;
                }
                lblTongBH.setText("Tổng số hồ sơ bảo hiểm: " + count);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tìm kiếm bảo hiểm: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private String layMaNVTuCombo(javax.swing.JComboBox<String> combo) {
        Object selected = combo.getSelectedItem();
        if (selected == null) {
            return "";
        }
        String text = selected.toString().trim();
        int dashIndex = text.indexOf(" - ");
        return dashIndex >= 0 ? text.substring(0, dashIndex).trim() : text;
    }

    private void themBaoHiem() {
        String maBH = txtMaBH.getText().trim();
        String maNV = layMaNVTuCombo(cboMaNVBH);
        String soSoBHXH = txtSosoBHXH.getText().trim();
        String soBHYT = txtSoBHYT.getText().trim();
        String mucDongStr = txtMucdongBH.getText().trim().replace(",", ".");
        Object noiKCBObj = cboNoiKCB.getEditor() != null && cboNoiKCB.isEditable()
                ? cboNoiKCB.getEditor().getItem()
                : cboNoiKCB.getSelectedItem();
        String noiKCB = noiKCBObj == null ? "" : noiKCBObj.toString().trim();

        if (maBH.isEmpty() || maNV.isEmpty() || soSoBHXH.isEmpty() || soBHYT.isEmpty() || mucDongStr.isEmpty() || noiKCB.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin bảo hiểm!",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double mucDong;
        try {
            mucDong = Double.parseDouble(mucDongStr);
            if (mucDong <= 0 || mucDong > 50) {
                JOptionPane.showMessageDialog(this, "Mức đóng (%) phải lớn hơn 0 và nhỏ hơn hoặc bằng 50!",
                        "Giá trị không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Mức đóng (%) phải là số hợp lệ (ví dụ: 10.5)!",
                    "Sai định dạng", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sqlCheck = "SELECT COUNT(*) FROM BaoHiem WHERE MaBH = ? OR MaNV = ? OR SoSoBHXH = ? OR SoBHYT = ?";
        String sqlInsert = "INSERT INTO BaoHiem (MaBH, MaNV, SoSoBHXH, SoBHYT, MucDongBH, NoiKhamChuaBenh) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                psCheck.setString(1, maBH);
                psCheck.setString(2, maNV);
                psCheck.setString(3, soSoBHXH);
                psCheck.setString(4, soBHYT);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this,
                                "Trùng Mã BH, Mã NV (mỗi NV chỉ có 1 hồ sơ BH), Số sổ BHXH hoặc Số thẻ BHYT!",
                                "Trùng dữ liệu", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {
                psInsert.setString(1, maBH);
                psInsert.setString(2, maNV);
                psInsert.setString(3, soSoBHXH);
                psInsert.setString(4, soBHYT);
                psInsert.setBigDecimal(5, new java.math.BigDecimal(String.valueOf(mucDong)));
                psInsert.setString(6, noiKCB);
                psInsert.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Thêm hồ sơ bảo hiểm thành công!",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
            lamMoiBaoHiem();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm bảo hiểm: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaBaoHiem() {
        String maBH = txtMaBH.getText().trim();
        if (maBH.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hồ sơ bảo hiểm trên bảng để sửa!",
                    "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maNV = layMaNVTuCombo(cboMaNVBH);
        String soSoBHXH = txtSosoBHXH.getText().trim();
        String soBHYT = txtSoBHYT.getText().trim();
        String mucDongStr = txtMucdongBH.getText().trim().replace(",", ".");
        Object noiKCBObj = cboNoiKCB.getEditor() != null && cboNoiKCB.isEditable()
                ? cboNoiKCB.getEditor().getItem()
                : cboNoiKCB.getSelectedItem();
        String noiKCB = noiKCBObj == null ? "" : noiKCBObj.toString().trim();

        if (maNV.isEmpty() || soSoBHXH.isEmpty() || soBHYT.isEmpty() || mucDongStr.isEmpty() || noiKCB.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin bảo hiểm!",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double mucDong;
        try {
            mucDong = Double.parseDouble(mucDongStr);
            if (mucDong <= 0 || mucDong > 50) {
                JOptionPane.showMessageDialog(this, "Mức đóng (%) phải lớn hơn 0 và nhỏ hơn hoặc bằng 50!",
                        "Giá trị không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Mức đóng (%) phải là số hợp lệ (ví dụ: 10.5)!",
                    "Sai định dạng", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sqlCheck = "SELECT COUNT(*) FROM BaoHiem WHERE MaBH <> ? AND (MaNV = ? OR SoSoBHXH = ? OR SoBHYT = ?)";
        String sqlUpdate = "UPDATE BaoHiem SET MaNV = ?, SoSoBHXH = ?, SoBHYT = ?, MucDongBH = ?, NoiKhamChuaBenh = ? WHERE MaBH = ?";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                psCheck.setString(1, maBH);
                psCheck.setString(2, maNV);
                psCheck.setString(3, soSoBHXH);
                psCheck.setString(4, soBHYT);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this,
                                "Nhân viên, Số sổ BHXH hoặc Số thẻ BHYT đang bị trùng với hồ sơ khác!",
                                "Trùng dữ liệu", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                psUpdate.setString(1, maNV);
                psUpdate.setString(2, soSoBHXH);
                psUpdate.setString(3, soBHYT);
                psUpdate.setBigDecimal(4, new java.math.BigDecimal(String.valueOf(mucDong)));
                psUpdate.setString(5, noiKCB);
                psUpdate.setString(6, maBH);
                int rows = psUpdate.executeUpdate();
                if (rows == 0) {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy hồ sơ bảo hiểm có mã: " + maBH,
                            "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            JOptionPane.showMessageDialog(this, "Cập nhật hồ sơ bảo hiểm thành công!",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
            lamMoiBaoHiem();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật bảo hiểm: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    private void chonDongKTKL() {
        int viewRow = tblKTKL.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = tblKTKL.convertRowIndexToModel(viewRow);

        String maKTKL = String.valueOf(modelKTKL.getValueAt(modelRow, 0));
        String maNV = String.valueOf(modelKTKL.getValueAt(modelRow, 1));
        String loai = String.valueOf(modelKTKL.getValueAt(modelRow, 2));
        String soTien = String.valueOf(modelKTKL.getValueAt(modelRow, 3)).replace(",", "").trim();
        String ngayQD = String.valueOf(modelKTKL.getValueAt(modelRow, 4));
        String lyDo = String.valueOf(modelKTKL.getValueAt(modelRow, 5));

        txtMaKTKL.setText(maKTKL);
        txtMaKTKL.setEditable(false);
        chonComboTheoMaNV(cboMaNVKTKL, maNV);
        cboLoaiKTKL.setSelectedItem(loai);
        txtSotienKTKL.setText(soTien);
        txtNgayQDKTKL.setText(ngayQD);
        txtLydoKTKL.setText(lyDo);
    }

    private void lamMoiBaoHiem() {
        txtMaBH.setText("");
        txtMaBH.setEditable(true);
        if (cboMaNVBH.getItemCount() > 0) {
            cboMaNVBH.setSelectedIndex(0);
        }
        txtSosoBHXH.setText("");
        txtSoBHYT.setText("");
        txtMucdongBH.setText("");
        if (cboNoiKCB.getItemCount() > 0) {
            cboNoiKCB.setSelectedIndex(0);
        }
        txtTimkiemBH.setText("");
        lblTamtinhBH.setText("Mức đóng tạm tính: Chưa có dữ liệu");
        tblBaohiem.clearSelection();
        loadDuLieuBaoHiem();
        txtMaBH.requestFocus();
    }

    private void lamMoiKTKL() {
        txtMaKTKL.setText("");
        txtMaKTKL.setEditable(true);
        if (cboMaNVKTKL.getItemCount() > 0) {
            cboMaNVKTKL.setSelectedIndex(0);
        }
        if (cboLoaiKTKL.getItemCount() > 0) {
            cboLoaiKTKL.setSelectedIndex(0);
        }
        txtSotienKTKL.setText("");
        txtNgayQDKTKL.setText("");
        txtLydoKTKL.setText("");
        txtTimkiemKTKL.setText("");
        cboLocloaiKTKL.setSelectedIndex(0);
        tblKTKL.clearSelection();
        loadDuLieuKTKL();
        txtMaKTKL.requestFocus();
    }
    
    private void chonDongBaoHiem() {
        int viewRow = tblBaohiem.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = tblBaohiem.convertRowIndexToModel(viewRow);

        String maBH = String.valueOf(modelBH.getValueAt(modelRow, 0));
        String maNV = String.valueOf(modelBH.getValueAt(modelRow, 1));
        String soSoBHXH = String.valueOf(modelBH.getValueAt(modelRow, 2));
        String soBHYT = String.valueOf(modelBH.getValueAt(modelRow, 3));
        String mucDong = String.valueOf(modelBH.getValueAt(modelRow, 4));
        String noiKCB = String.valueOf(modelBH.getValueAt(modelRow, 5));

        txtMaBH.setText(maBH);
        txtMaBH.setEditable(false);
        chonComboTheoMaNV(cboMaNVBH, maNV);
        txtSosoBHXH.setText(soSoBHXH);
        txtSoBHYT.setText(soBHYT);
        txtMucdongBH.setText(mucDong);
        cboNoiKCB.setSelectedItem(noiKCB);

        capNhatTamTinhBaoHiem(maNV, mucDong);
    }

    private void chonComboTheoMaNV(javax.swing.JComboBox<String> combo, String maNV) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            String item = combo.getItemAt(i);
            if (item != null && (item.equals(maNV) || item.startsWith(maNV + " -"))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void capNhatTamTinhBaoHiem(String maNV, String mucDongText) {
        double mucDong;
        try {
            mucDong = Double.parseDouble(mucDongText.trim());
        } catch (NumberFormatException e) {
            lblTamtinhBH.setText("Mức đóng tạm tính: Chưa có dữ liệu");
            return;
        }

        String sql = "SELECT TOP 1 LuongThoaThuan FROM HopDongLaoDong WHERE MaNV = ? ORDER BY NgayKy DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getBigDecimal("LuongThoaThuan") != null) {
                    double luong = rs.getBigDecimal("LuongThoaThuan").doubleValue();
                    double tienBH = luong * (mucDong / 100.0);
                    lblTamtinhBH.setText("Mức đóng tạm tính: " + dfTien.format(tienBH) + " VNĐ/tháng");
                    return;
                }
            }
        } catch (SQLException e) {
            // Không chặn giao diện nếu chưa có hợp đồng
        }
        lblTamtinhBH.setText("Mức đóng tạm tính: Chưa có lương hợp đồng (" + mucDongText + "%)");
    }
    
    private void khoiTaoBangCheDo() {
        modelBH = new DefaultTableModel(
                new Object[]{"Mã BH", "Mã NV", "Số sổ BHXH", "Số BHYT", "Mức đóng (%)", "Nơi KCB"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBaohiem.setModel(modelBH);

        modelKTKL = new DefaultTableModel(
                new Object[]{"Mã QĐ", "Mã NV", "Loại", "Số tiền", "Ngày QĐ", "Lý do"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKTKL.setModel(modelKTKL);

        cboNoiKCB.removeAllItems();
        cboNoiKCB.addItem("Bệnh viện Đa khoa Hà Nội");
        cboNoiKCB.addItem("Bệnh viện Thanh Nhàn");
        cboNoiKCB.addItem("Bệnh viện Bạch Mai");
        cboNoiKCB.addItem("Bệnh viện Xanh Pôn");
        
        tblBaohiem.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        tblBaohiem.setRowHeight(26);
        tblBaohiem.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));

        tblKTKL.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        tblKTKL.setRowHeight(26);
        tblKTKL.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
    }
    

    private void loadDanhSachNhanVien() {
        cboMaNVBH.removeAllItems();
        cboMaNVKTKL.removeAllItems();

        String sql = "SELECT MaNV, HoTen FROM NhanVien ORDER BY MaNV";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String item = rs.getString("MaNV") + " - " + rs.getString("HoTen");
                cboMaNVBH.addItem(item);
                cboMaNVKTKL.addItem(item);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách nhân viên: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDuLieuBaoHiem() {
        modelBH.setRowCount(0);
        String sql = "SELECT MaBH, MaNV, SoSoBHXH, SoBHYT, MucDongBH, NoiKhamChuaBenh FROM BaoHiem ORDER BY MaBH";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int count = 0;
            while (rs.next()) {
                modelBH.addRow(new Object[]{
                    rs.getString("MaBH"),
                    rs.getString("MaNV"),
                    rs.getString("SoSoBHXH"),
                    rs.getString("SoBHYT"),
                    rs.getBigDecimal("MucDongBH").stripTrailingZeros().toPlainString(),
                    rs.getString("NoiKhamChuaBenh")
                });
                count++;
            }
            lblTongBH.setText("Tổng số hồ sơ bảo hiểm: " + count);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu bảo hiểm: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDuLieuKTKL() {
        modelKTKL.setRowCount(0);
        String sql = "SELECT MaKTKL, MaNV, Loai, SoTien, NgayQuyetDinh, LyDo FROM KhenThuongKyLuat ORDER BY NgayQuyetDinh DESC, MaKTKL DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int count = 0;
            while (rs.next()) {
                modelKTKL.addRow(new Object[]{
                    rs.getString("MaKTKL"),
                    rs.getString("MaNV"),
                    rs.getString("Loai"),
                    dfTien.format(rs.getBigDecimal("SoTien")),
                    String.valueOf(rs.getDate("NgayQuyetDinh")),
                    rs.getString("LyDo")
                });
                count++;
            }
            lblTongKTKL.setText("Tổng số quyết định: " + count);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu khen thưởng - kỷ luật: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTieude = new javax.swing.JLabel();
        tabChedophucloi = new javax.swing.JTabbedPane();
        pnlTabbaohiem = new javax.swing.JPanel();
        pnlDanhsachBH = new javax.swing.JPanel();
        lblTimkiemBH = new javax.swing.JLabel();
        txtTimkiemBH = new javax.swing.JTextField();
        scrBaohiem = new javax.swing.JScrollPane();
        tblBaohiem = new javax.swing.JTable();
        lblTongBH = new javax.swing.JLabel();
        pnlThongtinBH = new javax.swing.JPanel();
        lblMaBH = new javax.swing.JLabel();
        txtMaBH = new javax.swing.JTextField();
        lblMaNVBH = new javax.swing.JLabel();
        cboMaNVBH = new javax.swing.JComboBox<>();
        lblSosoBHXH = new javax.swing.JLabel();
        txtSosoBHXH = new javax.swing.JTextField();
        lblSoBHYT = new javax.swing.JLabel();
        txtSoBHYT = new javax.swing.JTextField();
        lblMucdongBH = new javax.swing.JLabel();
        lblNoiKCB = new javax.swing.JLabel();
        txtMucdongBH = new javax.swing.JTextField();
        cboNoiKCB = new javax.swing.JComboBox<>();
        lblTamtinhBH = new javax.swing.JLabel();
        btnLammoiBH = new javax.swing.JButton();
        btnThemBH = new javax.swing.JButton();
        btnSuaBH = new javax.swing.JButton();
        btnXoaBH = new javax.swing.JButton();
        pnlTabKhenthuongkyluat = new javax.swing.JPanel();
        pnlDanhsachKTKL = new javax.swing.JPanel();
        lblTimkiemKTKL = new javax.swing.JLabel();
        txtTimkiemKTKL = new javax.swing.JTextField();
        lblLocloaiKTKL = new javax.swing.JLabel();
        cboLocloaiKTKL = new javax.swing.JComboBox<>();
        scrKTKL = new javax.swing.JScrollPane();
        tblKTKL = new javax.swing.JTable();
        lblTongKTKL = new javax.swing.JLabel();
        pnlThongtinKTKL = new javax.swing.JPanel();
        lblMaKTKL = new javax.swing.JLabel();
        txtMaKTKL = new javax.swing.JTextField();
        lblMaNVKTKL = new javax.swing.JLabel();
        cboMaNVKTKL = new javax.swing.JComboBox<>();
        lblGhichuKTKL = new javax.swing.JLabel();
        lblLoaiKTKL = new javax.swing.JLabel();
        lblSotienKTKL = new javax.swing.JLabel();
        lblNgayQDKTKL = new javax.swing.JLabel();
        lblLydoKTKL = new javax.swing.JLabel();
        cboLoaiKTKL = new javax.swing.JComboBox<>();
        txtSotienKTKL = new javax.swing.JTextField();
        txtNgayQDKTKL = new javax.swing.JTextField();
        txtLydoKTKL = new javax.swing.JTextField();
        btnLammoiKTKL = new javax.swing.JButton();
        btnThemKTKL = new javax.swing.JButton();
        btnSuaKTKL = new javax.swing.JButton();
        btnXoaKTKL = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Quản lý chế độ phúc lợi");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTieude.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTieude.setForeground(new java.awt.Color(0, 0, 102));
        lblTieude.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTieude.setText("CHẾ ĐỘ PHÚC LỢI & QUYẾT ĐỊNH NHÂN SỰ");
        getContentPane().add(lblTieude, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 14, 980, 34));

        pnlTabbaohiem.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlDanhsachBH.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Danh sách bảo hiểm", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlDanhsachBH.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTimkiemBH.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTimkiemBH.setText("Tìm kiếm:");
        pnlDanhsachBH.add(lblTimkiemBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 27, 72, 26));

        txtTimkiemBH.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlDanhsachBH.add(txtTimkiemBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 27, 430, 28));

        tblBaohiem.setFont(new java.awt.Font("Segoe UI", 0, 2)); // NOI18N
        tblBaohiem.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Mã bảo hiểm", "Mã NV", "Số sổ BHXH", "Số BHYT", "Mức đóng (%)", "Nơi khám chữa bệnh"
            }
        ));
        scrBaohiem.setViewportView(tblBaohiem);

        pnlDanhsachBH.add(scrBaohiem, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 63, 506, 388));

        lblTongBH.setText("Tổng số hồ sơ bảo hiểm: 0");
        pnlDanhsachBH.add(lblTongBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 466, 300, 24));

        pnlTabbaohiem.add(pnlDanhsachBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 12, 535, 500));

        pnlThongtinBH.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin bảo hiểm", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlThongtinBH.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblMaBH.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMaBH.setText("Mã bảo hiểm:");
        pnlThongtinBH.add(lblMaBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 36, 115, 24));

        txtMaBH.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinBH.add(txtMaBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(136, 34, 220, 28));

        lblMaNVBH.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMaNVBH.setText("Nhân viên:");
        pnlThongtinBH.add(lblMaNVBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 78, 115, 24));

        cboMaNVBH.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinBH.add(cboMaNVBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(136, 76, 220, 28));

        lblSosoBHXH.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblSosoBHXH.setText("Số sổ BHXH:");
        pnlThongtinBH.add(lblSosoBHXH, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 120, 115, 24));

        txtSosoBHXH.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinBH.add(txtSosoBHXH, new org.netbeans.lib.awtextra.AbsoluteConstraints(136, 118, 220, 28));

        lblSoBHYT.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblSoBHYT.setText("Số thẻ BHYT:");
        pnlThongtinBH.add(lblSoBHYT, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 162, 115, 24));

        txtSoBHYT.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinBH.add(txtSoBHYT, new org.netbeans.lib.awtextra.AbsoluteConstraints(136, 160, 220, 28));

        lblMucdongBH.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMucdongBH.setText("Mức đóng (%):");
        pnlThongtinBH.add(lblMucdongBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 204, 115, 24));

        lblNoiKCB.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNoiKCB.setText("Nơi KCB:");
        pnlThongtinBH.add(lblNoiKCB, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 246, 115, 24));

        txtMucdongBH.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinBH.add(txtMucdongBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(136, 202, 220, 28));

        cboNoiKCB.setEditable(true);
        cboNoiKCB.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinBH.add(cboNoiKCB, new org.netbeans.lib.awtextra.AbsoluteConstraints(136, 244, 220, 28));

        lblTamtinhBH.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTamtinhBH.setForeground(new java.awt.Color(101, 116, 139));
        lblTamtinhBH.setText("Mức đóng tạm tính: Chưa có dữ liệu");
        pnlThongtinBH.add(lblTamtinhBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 284, 340, 22));

        btnLammoiBH.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLammoiBH.setText("Làm mới");
        btnLammoiBH.setOpaque(true);
        pnlThongtinBH.add(btnLammoiBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(204, 374, 142, 36));

        btnThemBH.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnThemBH.setText("Thêm");
        btnThemBH.setOpaque(true);
        pnlThongtinBH.add(btnThemBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 324, 142, 36));

        btnSuaBH.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSuaBH.setText("Sửa");
        btnSuaBH.setOpaque(true);
        pnlThongtinBH.add(btnSuaBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(204, 324, 142, 36));

        btnXoaBH.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnXoaBH.setText("Xóa");
        btnXoaBH.setOpaque(true);
        pnlThongtinBH.add(btnXoaBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 374, 142, 36));

        pnlTabbaohiem.add(pnlThongtinBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(557, 12, 374, 500));

        tabChedophucloi.addTab("Bảo Hiểm", pnlTabbaohiem);

        pnlTabKhenthuongkyluat.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlDanhsachKTKL.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Danh sách khen thưởng - Kỷ luật", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlDanhsachKTKL.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTimkiemKTKL.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTimkiemKTKL.setText("Tìm kiếm:");
        pnlDanhsachKTKL.add(lblTimkiemKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 26, 66, 24));

        txtTimkiemKTKL.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlDanhsachKTKL.add(txtTimkiemKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(84, 26, 236, 28));

        lblLocloaiKTKL.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblLocloaiKTKL.setText("Loại:");
        pnlDanhsachKTKL.add(lblLocloaiKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 26, 38, 24));

        cboLocloaiKTKL.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cboLocloaiKTKL.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Khen thưởng", "Kỷ luật" }));
        pnlDanhsachKTKL.add(cboLocloaiKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 24, 150, 28));

        tblKTKL.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblKTKL.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Mã QĐ", "Mã NV", "Loại", "Số tiền", "Ngày QĐ", "Lý do"
            }
        ));
        scrKTKL.setViewportView(tblKTKL);

        pnlDanhsachKTKL.add(scrKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 62, 506, 382));

        lblTongKTKL.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTongKTKL.setText("Tổng số quyết định: 0");
        pnlDanhsachKTKL.add(lblTongKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 452, 300, 24));

        pnlTabKhenthuongkyluat.add(pnlDanhsachKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 12, 535, 520));

        pnlThongtinKTKL.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin quyết định", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlThongtinKTKL.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblMaKTKL.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMaKTKL.setText("Mã quyết định:");
        pnlThongtinKTKL.add(lblMaKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 36, 115, 24));

        txtMaKTKL.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinKTKL.add(txtMaKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(136, 34, 220, 28));

        lblMaNVKTKL.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMaNVKTKL.setText("Nhân viên:");
        pnlThongtinKTKL.add(lblMaNVKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 78, 115, 24));

        cboMaNVKTKL.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinKTKL.add(cboMaNVKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(136, 76, 220, 28));

        lblGhichuKTKL.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblGhichuKTKL.setText("Lưu ý: Khen thưởng (+ lương), Kỷ luật (- lương)");
        pnlThongtinKTKL.add(lblGhichuKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 284, 340, 22));

        lblLoaiKTKL.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblLoaiKTKL.setText("Loại:");
        pnlThongtinKTKL.add(lblLoaiKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 120, 115, 24));

        lblSotienKTKL.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblSotienKTKL.setText("Số tiền ( VNĐ):");
        pnlThongtinKTKL.add(lblSotienKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 162, 115, 24));

        lblNgayQDKTKL.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNgayQDKTKL.setText("Ngày QĐ:");
        pnlThongtinKTKL.add(lblNgayQDKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 204, 115, 24));

        lblLydoKTKL.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblLydoKTKL.setText("Lý do:");
        pnlThongtinKTKL.add(lblLydoKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 246, 115, 24));

        cboLoaiKTKL.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cboLoaiKTKL.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Khen thưởng", "Kỷ luật" }));
        pnlThongtinKTKL.add(cboLoaiKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(136, 118, 220, 28));

        txtSotienKTKL.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinKTKL.add(txtSotienKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(136, 160, 220, 28));

        txtNgayQDKTKL.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinKTKL.add(txtNgayQDKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(136, 202, 220, 28));

        txtLydoKTKL.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinKTKL.add(txtLydoKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(136, 244, 220, 28));

        btnLammoiKTKL.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLammoiKTKL.setText("Làm mới");
        btnLammoiKTKL.setOpaque(true);
        pnlThongtinKTKL.add(btnLammoiKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(204, 374, 142, 36));

        btnThemKTKL.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnThemKTKL.setText("Thêm");
        btnThemKTKL.setOpaque(true);
        pnlThongtinKTKL.add(btnThemKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 324, 142, 36));

        btnSuaKTKL.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSuaKTKL.setText("Sửa");
        btnSuaKTKL.setOpaque(true);
        pnlThongtinKTKL.add(btnSuaKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(204, 324, 142, 36));

        btnXoaKTKL.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnXoaKTKL.setText("Xóa");
        btnXoaKTKL.setOpaque(true);
        pnlThongtinKTKL.add(btnXoaKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 374, 142, 36));

        pnlTabKhenthuongkyluat.add(pnlThongtinKTKL, new org.netbeans.lib.awtextra.AbsoluteConstraints(557, 12, 374, 510));

        tabChedophucloi.addTab("Khen Thưởng - Kỷ Luật", pnlTabKhenthuongkyluat);

        getContentPane().add(tabChedophucloi, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 56, 948, 600));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new CheDoPhucLoiForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLammoiBH;
    private javax.swing.JButton btnLammoiKTKL;
    private javax.swing.JButton btnSuaBH;
    private javax.swing.JButton btnSuaKTKL;
    private javax.swing.JButton btnThemBH;
    private javax.swing.JButton btnThemKTKL;
    private javax.swing.JButton btnXoaBH;
    private javax.swing.JButton btnXoaKTKL;
    private javax.swing.JComboBox<String> cboLoaiKTKL;
    private javax.swing.JComboBox<String> cboLocloaiKTKL;
    private javax.swing.JComboBox<String> cboMaNVBH;
    private javax.swing.JComboBox<String> cboMaNVKTKL;
    private javax.swing.JComboBox<String> cboNoiKCB;
    private javax.swing.JLabel lblGhichuKTKL;
    private javax.swing.JLabel lblLoaiKTKL;
    private javax.swing.JLabel lblLocloaiKTKL;
    private javax.swing.JLabel lblLydoKTKL;
    private javax.swing.JLabel lblMaBH;
    private javax.swing.JLabel lblMaKTKL;
    private javax.swing.JLabel lblMaNVBH;
    private javax.swing.JLabel lblMaNVKTKL;
    private javax.swing.JLabel lblMucdongBH;
    private javax.swing.JLabel lblNgayQDKTKL;
    private javax.swing.JLabel lblNoiKCB;
    private javax.swing.JLabel lblSoBHYT;
    private javax.swing.JLabel lblSosoBHXH;
    private javax.swing.JLabel lblSotienKTKL;
    private javax.swing.JLabel lblTamtinhBH;
    private javax.swing.JLabel lblTieude;
    private javax.swing.JLabel lblTimkiemBH;
    private javax.swing.JLabel lblTimkiemKTKL;
    private javax.swing.JLabel lblTongBH;
    private javax.swing.JLabel lblTongKTKL;
    private javax.swing.JPanel pnlDanhsachBH;
    private javax.swing.JPanel pnlDanhsachKTKL;
    private javax.swing.JPanel pnlTabKhenthuongkyluat;
    private javax.swing.JPanel pnlTabbaohiem;
    private javax.swing.JPanel pnlThongtinBH;
    private javax.swing.JPanel pnlThongtinKTKL;
    private javax.swing.JScrollPane scrBaohiem;
    private javax.swing.JScrollPane scrKTKL;
    private javax.swing.JTabbedPane tabChedophucloi;
    private javax.swing.JTable tblBaohiem;
    private javax.swing.JTable tblKTKL;
    private javax.swing.JTextField txtLydoKTKL;
    private javax.swing.JTextField txtMaBH;
    private javax.swing.JTextField txtMaKTKL;
    private javax.swing.JTextField txtMucdongBH;
    private javax.swing.JTextField txtNgayQDKTKL;
    private javax.swing.JTextField txtSoBHYT;
    private javax.swing.JTextField txtSosoBHXH;
    private javax.swing.JTextField txtSotienKTKL;
    private javax.swing.JTextField txtTimkiemBH;
    private javax.swing.JTextField txtTimkiemKTKL;
    // End of variables declaration//GEN-END:variables
}
