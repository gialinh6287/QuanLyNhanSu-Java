package gui;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import utils.DBConnection;
import javax.swing.table.DefaultTableModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;


public class CongVaPhepForm extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(CongVaPhepForm.class.getName());

    public CongVaPhepForm() {
        initComponents();
        initComboBoxData();
        loadNhanVienComboBox();
        loadChamCong();
        ganSuKienChamCong();
        ganSuKienNutChamCong();
        loadNghiPhep();
        ganSuKienNghiPhep();
        ganSuKienTimKiem();
    }
    
    
    private void locBang(javax.swing.JTable table, javax.swing.JTextField txtSearch,
                         javax.swing.JLabel lblTong, String prefix) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(keyword)));
        }
        lblTong.setText(prefix + table.getRowCount());
    }

    private void ganSuKienTimKiem() {
        txtTimkiemCC.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                locBang(tblChamcong, txtTimkiemCC, lblTongCC, "Tổng số bản ghi: ");
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                locBang(tblChamcong, txtTimkiemCC, lblTongCC, "Tổng số bản ghi: ");
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                locBang(tblChamcong, txtTimkiemCC, lblTongCC, "Tổng số bản ghi: ");
            }
        });

        txtTimkiemNP.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                locBang(tblNghiphep, txtTimkiemNP, lblTongNP, "Tổng số đơn nghỉ: ");
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                locBang(tblNghiphep, txtTimkiemNP, lblTongNP, "Tổng số đơn nghỉ: ");
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                locBang(tblNghiphep, txtTimkiemNP, lblTongNP, "Tổng số đơn nghỉ: ");
            }
        });
    }
    
    private void loadNghiPhep() {
        DefaultTableModel model = (DefaultTableModel) tblNghiphep.getModel();
        model.setRowCount(0);

        String sql = "SELECT MaNghiPhep, MaNV, LoaiNghiPhep, TuNgay, DenNgay, LyDo, TrangThaiDuyet FROM NghiPhep ORDER BY TuNgay DESC, MaNghiPhep";
        int count = 0;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("MaNghiPhep"),
                    rs.getString("MaNV"),
                    rs.getString("LoaiNghiPhep"),
                    rs.getDate("TuNgay"),
                    rs.getDate("DenNgay"),
                    rs.getString("LyDo"),
                    rs.getString("TrangThaiDuyet")
                });
                count++;
            }
            lblTongNP.setText("Tổng số đơn nghỉ: " + count);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi tải dữ liệu nghỉ phép: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void lamMoiFormNghiPhep() {
        txtMaNP.setText("");
        if (cboMaNVNP.getItemCount() > 0) {
            cboMaNVNP.setSelectedIndex(0);
        }
        if (cboLoaiNP.getItemCount() > 0) {
            cboLoaiNP.setSelectedIndex(0);
        }
        txtTungay.setText("");
        txtDenngay.setText("");
        txtLydo.setText("");
        if (cboTrangthaiNP.getItemCount() > 0) {
            cboTrangthaiNP.setSelectedIndex(0);
        }
        tblNghiphep.clearSelection();
        txtMaNP.requestFocus();
    }

    private void themNghiPhep() {
        String maNP = txtMaNP.getText().trim();
        String maNV = cboMaNVNP.getSelectedItem() != null ? cboMaNVNP.getSelectedItem().toString() : "";
        String loaiNP = cboLoaiNP.getSelectedItem() != null ? cboLoaiNP.getSelectedItem().toString() : "";
        String tuNgayStr = txtTungay.getText().trim();
        String denNgayStr = txtDenngay.getText().trim();
        String lyDo = txtLydo.getText().trim();
        String trangThai = cboTrangthaiNP.getSelectedItem() != null ? cboTrangthaiNP.getSelectedItem().toString() : "Chờ duyệt";

        if (maNP.isEmpty() || maNV.isEmpty() || tuNgayStr.isEmpty() || denNgayStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập đầy đủ Mã nghỉ phép, Nhân viên, Từ ngày và Đến ngày.",
                    "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            java.sql.Date tuNgay = java.sql.Date.valueOf(tuNgayStr);
            java.sql.Date denNgay = java.sql.Date.valueOf(denNgayStr);

            if (denNgay.before(tuNgay)) {
                JOptionPane.showMessageDialog(this,
                        "Đến ngày không được nhỏ hơn Từ ngày.",
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String sql = "INSERT INTO NghiPhep (MaNghiPhep, MaNV, LoaiNghiPhep, TuNgay, DenNgay, LyDo, TrangThaiDuyet) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, maNP);
                ps.setString(2, maNV);
                ps.setString(3, loaiNP);
                ps.setDate(4, tuNgay);
                ps.setDate(5, denNgay);
                ps.setString(6, lyDo.isEmpty() ? null : lyDo);
                ps.setString(7, trangThai);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Thêm đơn nghỉ phép thành công!");
                loadNghiPhep();
                lamMoiFormNghiPhep();
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ngày phải nhập đúng định dạng yyyy-MM-dd (ví dụ: 2026-11-26).",
                    "Lỗi định dạng ngày", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2627 || ex.getErrorCode() == 2601) {
                JOptionPane.showMessageDialog(this,
                        "Mã nghỉ phép [" + maNP + "] đã tồn tại! Vui lòng nhập mã nghỉ phép khác.",
                        "Trùng mã nghỉ phép", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Lỗi thêm đơn nghỉ phép: " + ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void suaNghiPhep() {
        String maNP = txtMaNP.getText().trim();
        if (maNP.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn hoặc nhập Mã nghỉ phép cần sửa.",
                    "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maNV = cboMaNVNP.getSelectedItem() != null ? cboMaNVNP.getSelectedItem().toString() : "";
        String loaiNP = cboLoaiNP.getSelectedItem() != null ? cboLoaiNP.getSelectedItem().toString() : "";
        String tuNgayStr = txtTungay.getText().trim();
        String denNgayStr = txtDenngay.getText().trim();
        String lyDo = txtLydo.getText().trim();
        String trangThai = cboTrangthaiNP.getSelectedItem() != null ? cboTrangthaiNP.getSelectedItem().toString() : "Chờ duyệt";

        if (maNV.isEmpty() || tuNgayStr.isEmpty() || denNgayStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập đầy đủ Nhân viên, Từ ngày và Đến ngày.",
                    "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            java.sql.Date tuNgay = java.sql.Date.valueOf(tuNgayStr);
            java.sql.Date denNgay = java.sql.Date.valueOf(denNgayStr);

            if (denNgay.before(tuNgay)) {
                JOptionPane.showMessageDialog(this,
                        "Đến ngày không được nhỏ hơn Từ ngày.",
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String sql = "UPDATE NghiPhep SET MaNV = ?, LoaiNghiPhep = ?, TuNgay = ?, DenNgay = ?, LyDo = ?, TrangThaiDuyet = ? WHERE MaNghiPhep = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, maNV);
                ps.setString(2, loaiNP);
                ps.setDate(3, tuNgay);
                ps.setDate(4, denNgay);
                ps.setString(5, lyDo.isEmpty() ? null : lyDo);
                ps.setString(6, trangThai);
                ps.setString(7, maNP);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Cập nhật đơn nghỉ phép thành công!");
                    loadNghiPhep();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Không tìm thấy Mã nghỉ phép để sửa.",
                            "Thông báo", JOptionPane.WARNING_MESSAGE);
                }
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ngày phải nhập đúng định dạng yyyy-MM-dd (ví dụ: 2026-11-26).",
                    "Lỗi định dạng ngày", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi cập nhật đơn nghỉ phép: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaNghiPhep() {
        String maNP = txtMaNP.getText().trim();
        if (maNP.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn hoặc nhập Mã nghỉ phép cần xóa.",
                    "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa đơn nghỉ phép [" + maNP + "] không?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM NghiPhep WHERE MaNghiPhep = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNP);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Xóa đơn nghỉ phép thành công!");
                loadNghiPhep();
                lamMoiFormNghiPhep();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Không tìm thấy Mã nghỉ phép để xóa.",
                        "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi xóa đơn nghỉ phép: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ganSuKienNghiPhep() {
        tblNghiphep.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tblNghiphep.getSelectedRow();
                if (row >= 0) {
                    txtMaNP.setText(String.valueOf(tblNghiphep.getValueAt(row, 0)));
                    cboMaNVNP.setSelectedItem(String.valueOf(tblNghiphep.getValueAt(row, 1)));
                    cboLoaiNP.setSelectedItem(String.valueOf(tblNghiphep.getValueAt(row, 2)));
                    Object tuNgayVal = tblNghiphep.getValueAt(row, 3);
                    Object denNgayVal = tblNghiphep.getValueAt(row, 4);
                    Object lyDoVal = tblNghiphep.getValueAt(row, 5);
                    txtTungay.setText(tuNgayVal != null ? tuNgayVal.toString() : "");
                    txtDenngay.setText(denNgayVal != null ? denNgayVal.toString() : "");
                    txtLydo.setText(lyDoVal != null ? lyDoVal.toString() : "");
                    cboTrangthaiNP.setSelectedItem(String.valueOf(tblNghiphep.getValueAt(row, 6)));
                }
            }
        });

        btnThemNP.addActionListener(e -> themNghiPhep());
        btnSuaNP.addActionListener(e -> suaNghiPhep());
        btnXoaNP.addActionListener(e -> xoaNghiPhep());
        btnLammoiNP.addActionListener(e -> lamMoiFormNghiPhep());
    }
    
    private void lamMoiFormChamCong() {
        txtMaCC.setText("");
        if (cboMaNVCC.getItemCount() > 0) {
            cboMaNVCC.setSelectedIndex(0);
        }
        if (cboThangCC.getItemCount() > 0) {
            cboThangCC.setSelectedIndex(0);
        }
        txtNamCC.setText("");
        txtNgaythuong.setText("");
        txtNgaycuoituan.setText("");
        lblQuydoicong.setText("Công quy đổi: 0.0 ngày");
        tblChamcong.clearSelection();
        txtMaCC.requestFocus();
    }

    private void themChamCong() {
        String maCC = txtMaCC.getText().trim();
        String maNV = cboMaNVCC.getSelectedItem() != null ? cboMaNVCC.getSelectedItem().toString() : "";
        int thang = Integer.parseInt(cboThangCC.getSelectedItem().toString());
        String namStr = txtNamCC.getText().trim();
        String thuongStr = txtNgaythuong.getText().trim();
        String cuoiTuanStr = txtNgaycuoituan.getText().trim();

        if (maCC.isEmpty() || maNV.isEmpty() || namStr.isEmpty() || thuongStr.isEmpty() || cuoiTuanStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin chấm công.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int nam = Integer.parseInt(namStr);
            double soNgayThuong = Double.parseDouble(thuongStr);
            double soNgayCuoiTuan = Double.parseDouble(cuoiTuanStr);

            if (nam < 1900 || nam > 2100 || soNgayThuong < 0 || soNgayCuoiTuan < 0) {
                JOptionPane.showMessageDialog(this, "Năm hoặc số ngày công không hợp lệ.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String sql = "INSERT INTO ChamCong (MaCC, MaNV, Thang, Nam, SoNgayThuong, SoNgayCuoiTuan) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, maCC);
                ps.setString(2, maNV);
                ps.setInt(3, thang);
                ps.setInt(4, nam);
                ps.setDouble(5, soNgayThuong);
                ps.setDouble(6, soNgayCuoiTuan);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Thêm bản ghi chấm công thành công!");
                loadChamCong();
                lamMoiFormChamCong();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Năm và số ngày công phải là số hợp lệ.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2627 || ex.getErrorCode() == 2601) {
                JOptionPane.showMessageDialog(this,
                        "Mã chấm công [" + maCC + "] đã tồn tại! Vui lòng nhập mã khác (ví dụ: CC03).",
                        "Trùng mã chấm công", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Lỗi thêm chấm công: " + ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void suaChamCong() {
        String maCC = txtMaCC.getText().trim();
        if (maCC.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hoặc nhập Mã chấm công cần sửa.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maNV = cboMaNVCC.getSelectedItem() != null ? cboMaNVCC.getSelectedItem().toString() : "";
        int thang = Integer.parseInt(cboThangCC.getSelectedItem().toString());
        String namStr = txtNamCC.getText().trim();
        String thuongStr = txtNgaythuong.getText().trim();
        String cuoiTuanStr = txtNgaycuoituan.getText().trim();

        if (maNV.isEmpty() || namStr.isEmpty() || thuongStr.isEmpty() || cuoiTuanStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin chấm công.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int nam = Integer.parseInt(namStr);
            double soNgayThuong = Double.parseDouble(thuongStr);
            double soNgayCuoiTuan = Double.parseDouble(cuoiTuanStr);

            if (nam < 1900 || nam > 2100 || soNgayThuong < 0 || soNgayCuoiTuan < 0) {
                JOptionPane.showMessageDialog(this, "Năm hoặc số ngày công không hợp lệ.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String sql = "UPDATE ChamCong SET MaNV = ?, Thang = ?, Nam = ?, SoNgayThuong = ?, SoNgayCuoiTuan = ? WHERE MaCC = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, maNV);
                ps.setInt(2, thang);
                ps.setInt(3, nam);
                ps.setDouble(4, soNgayThuong);
                ps.setDouble(5, soNgayCuoiTuan);
                ps.setString(6, maCC);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Cập nhật chấm công thành công!");
                    loadChamCong();
                    capNhatCongQuyDoi();
                } else {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy Mã chấm công để sửa.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Năm và số ngày công phải là số hợp lệ.", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật chấm công: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaChamCong() {
        String maCC = txtMaCC.getText().trim();
        if (maCC.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hoặc nhập Mã chấm công cần xóa.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa bản ghi chấm công [" + maCC + "] không?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM ChamCong WHERE MaCC = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maCC);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Xóa bản ghi chấm công thành công!");
                loadChamCong();
                lamMoiFormChamCong();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy Mã chấm công để xóa.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi xóa chấm công: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ganSuKienNutChamCong() {
        btnThemCC.addActionListener(e -> themChamCong());
        btnSuaCC.addActionListener(e -> suaChamCong());
        btnXoaCC.addActionListener(e -> xoaChamCong());
        btnLammoiCC.addActionListener(e -> lamMoiFormChamCong());

        java.awt.event.KeyAdapter tinhCongListener = new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                capNhatCongQuyDoi();
            }
        };
        txtNgaythuong.addKeyListener(tinhCongListener);
        txtNgaycuoituan.addKeyListener(tinhCongListener);
    }
    
    private void loadChamCong() {
        DefaultTableModel model = (DefaultTableModel) tblChamcong.getModel();
        model.setRowCount(0);

        String sql = "SELECT MaCC, MaNV, Thang, Nam, SoNgayThuong, SoNgayCuoiTuan FROM ChamCong ORDER BY Nam DESC, Thang DESC, MaCC";
        int count = 0;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("MaCC"),
                    rs.getString("MaNV"),
                    rs.getInt("Thang"),
                    rs.getInt("Nam"),
                    rs.getDouble("SoNgayThuong"),
                    rs.getDouble("SoNgayCuoiTuan")
                });
                count++;
            }
            lblTongCC.setText("Tổng số bản ghi: " + count);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi tải dữ liệu chấm công: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void capNhatCongQuyDoi() {
        try {
            String thuongStr = txtNgaythuong.getText().trim();
            String cuoiTuanStr = txtNgaycuoituan.getText().trim();

            double ngayThuong = thuongStr.isEmpty() ? 0 : Double.parseDouble(thuongStr);
            double ngayCuoiTuan = cuoiTuanStr.isEmpty() ? 0 : Double.parseDouble(cuoiTuanStr);

            double congQuyDoi = ngayThuong * 1.0 + ngayCuoiTuan * 2.0;
            lblQuydoicong.setText(String.format("Công quy đổi: %.1f ngày", congQuyDoi));
        } catch (NumberFormatException ex) {
            lblQuydoicong.setText("Công quy đổi: -- ngày");
        }
    }

    private void ganSuKienChamCong() {
        tblChamcong.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tblChamcong.getSelectedRow();
                if (row >= 0) {
                    txtMaCC.setText(String.valueOf(tblChamcong.getValueAt(row, 0)));
                    cboMaNVCC.setSelectedItem(String.valueOf(tblChamcong.getValueAt(row, 1)));
                    cboThangCC.setSelectedItem(String.valueOf(tblChamcong.getValueAt(row, 2)));
                    txtNamCC.setText(String.valueOf(tblChamcong.getValueAt(row, 3)));
                    txtNgaythuong.setText(String.valueOf(tblChamcong.getValueAt(row, 4)));
                    txtNgaycuoituan.setText(String.valueOf(tblChamcong.getValueAt(row, 5)));
                    capNhatCongQuyDoi();
                }
            }
        });
    }
    
    private void initComboBoxData() {
        // 1. Nạp tháng 1 -> 12 cho tab Chấm công
        DefaultComboBoxModel<String> thangModel = new DefaultComboBoxModel<>();
        for (int i = 1; i <= 12; i++) {
            thangModel.addElement(String.valueOf(i));
        }
        cboThangCC.setModel(thangModel);

        // 2. Nạp 3 loại nghỉ phép cho tab Nghỉ phép
        cboLoaiNP.setModel(new DefaultComboBoxModel<>(new String[]{
            "Nghỉ phép năm",
            "Nghỉ ốm",
            "Nghỉ không lương"
        }));

        // 3. Nạp 3 trạng thái duyệt cho tab Nghỉ phép
        cboTrangthaiNP.setModel(new DefaultComboBoxModel<>(new String[]{
            "Chờ duyệt",
            "Đã duyệt",
            "Từ chối"
        }));
    }

    private void loadNhanVienComboBox() {
        DefaultComboBoxModel<String> nvModelCC = new DefaultComboBoxModel<>();
        DefaultComboBoxModel<String> nvModelNP = new DefaultComboBoxModel<>();

        String sql = "SELECT MaNV FROM NhanVien ORDER BY MaNV";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String maNV = rs.getString("MaNV");
                nvModelCC.addElement(maNV);
                nvModelNP.addElement(maNV);
            }

            cboMaNVCC.setModel(nvModelCC);
            cboMaNVNP.setModel(nvModelNP);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi tải danh sách nhân viên: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabCongPhep = new javax.swing.JTabbedPane();
        pnlTabChamCong = new javax.swing.JPanel();
        pnlDanhsachCC = new javax.swing.JPanel();
        lblTimkiemCC = new javax.swing.JLabel();
        txtTimkiemCC = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblChamcong = new javax.swing.JTable();
        lblTongCC = new javax.swing.JLabel();
        pnlThongtinCC = new javax.swing.JPanel();
        lblMaCC = new javax.swing.JLabel();
        txtMaCC = new javax.swing.JTextField();
        lblMaNVCC = new javax.swing.JLabel();
        cboMaNVCC = new javax.swing.JComboBox<>();
        lblThangCC = new javax.swing.JLabel();
        cboThangCC = new javax.swing.JComboBox<>();
        lblNamCC = new javax.swing.JLabel();
        txtNamCC = new javax.swing.JTextField();
        lblNgaycuoituan = new javax.swing.JLabel();
        txtNgaycuoituan = new javax.swing.JTextField();
        lblNgaythuong = new javax.swing.JLabel();
        txtNgaythuong = new javax.swing.JTextField();
        lblQuydoicong = new javax.swing.JLabel();
        btnLammoiCC = new javax.swing.JButton();
        btnThemCC = new javax.swing.JButton();
        btnSuaCC = new javax.swing.JButton();
        btnXoaCC = new javax.swing.JButton();
        pnlTabNghiPhep = new javax.swing.JPanel();
        pnlDanhsachNP = new javax.swing.JPanel();
        lblTimkiemNP = new javax.swing.JLabel();
        txtTimkiemNP = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblNghiphep = new javax.swing.JTable();
        lblTongNP = new javax.swing.JLabel();
        pnlThongtinNP = new javax.swing.JPanel();
        lblMaNVNP = new javax.swing.JLabel();
        txtMaNP = new javax.swing.JTextField();
        lblLoaiNP = new javax.swing.JLabel();
        cboMaNVNP = new javax.swing.JComboBox<>();
        lblMaNP = new javax.swing.JLabel();
        cboLoaiNP = new javax.swing.JComboBox<>();
        lblTungay = new javax.swing.JLabel();
        txtTungay = new javax.swing.JTextField();
        lblDenngay = new javax.swing.JLabel();
        txtDenngay = new javax.swing.JTextField();
        lblLydo = new javax.swing.JLabel();
        txtLydo = new javax.swing.JTextField();
        lblTrangthaiNP = new javax.swing.JLabel();
        cboTrangthaiNP = new javax.swing.JComboBox<>();
        btnLammoiNP = new javax.swing.JButton();
        btnThemNP = new javax.swing.JButton();
        btnSuaNP = new javax.swing.JButton();
        btnXoaNP = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlTabChamCong.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlDanhsachCC.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Danh sách chấm công", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlDanhsachCC.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTimkiemCC.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lblTimkiemCC.setText("Tìm kiếm:");
        pnlDanhsachCC.add(lblTimkiemCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 42, 75, 28));
        pnlDanhsachCC.add(txtTimkiemCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(96, 42, 435, 30));

        tblChamcong.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Mã chấm công", "Mã nhân viên", "Tháng", "Năm", "Ngày thường", "Cuối tuần"
            }
        ));
        jScrollPane1.setViewportView(tblChamcong);

        pnlDanhsachCC.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 84, 518, 460));

        lblTongCC.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTongCC.setText("Tổng số bản ghi: 0");
        pnlDanhsachCC.add(lblTongCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 558, 260, 28));

        pnlTabChamCong.add(pnlDanhsachCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 14, 550, 610));

        pnlThongtinCC.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin chấm công", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlThongtinCC.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblMaCC.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblMaCC.setText("Mã chấm công:");
        pnlThongtinCC.add(lblMaCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 38, 180, 24));

        txtMaCC.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinCC.add(txtMaCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 66, 325, 30));

        lblMaNVCC.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblMaNVCC.setText("Nhân viên (Mã NV):");
        pnlThongtinCC.add(lblMaNVCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 106, 220, 24));

        cboMaNVCC.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinCC.add(cboMaNVCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 134, 220, 24));

        lblThangCC.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblThangCC.setText("Tháng:");
        pnlThongtinCC.add(lblThangCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 176, 140, 24));

        cboThangCC.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinCC.add(cboThangCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 204, 152, 30));

        lblNamCC.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblNamCC.setText("Năm:");
        pnlThongtinCC.add(lblNamCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(191, 176, 140, 24));

        txtNamCC.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinCC.add(txtNamCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(191, 204, 152, 30));

        lblNgaycuoituan.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblNgaycuoituan.setText("Số ngày cuối tuần (Hệ số x2):");
        pnlThongtinCC.add(lblNgaycuoituan, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 314, 300, 24));

        txtNgaycuoituan.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinCC.add(txtNgaycuoituan, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 342, 325, 30));

        lblNgaythuong.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblNgaythuong.setText("Số ngày thường (Hệ số 1.0):");
        pnlThongtinCC.add(lblNgaythuong, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 246, 280, 24));

        txtNgaythuong.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinCC.add(txtNgaythuong, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 274, 325, 30));

        lblQuydoicong.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblQuydoicong.setForeground(new java.awt.Color(0, 0, 102));
        lblQuydoicong.setText("Công quy đổi: 0.0 ngày");
        pnlThongtinCC.add(lblQuydoicong, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 382, 325, 26));

        btnLammoiCC.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnLammoiCC.setText("Làm mới");
        pnlThongtinCC.add(btnLammoiCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(188, 474, 155, 36));

        btnThemCC.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnThemCC.setText("Thêm");
        pnlThongtinCC.add(btnThemCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 424, 155, 36));

        btnSuaCC.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnSuaCC.setText("Sửa");
        pnlThongtinCC.add(btnSuaCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(188, 424, 155, 36));

        btnXoaCC.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnXoaCC.setText("Xóa");
        pnlThongtinCC.add(btnXoaCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 474, 155, 36));

        pnlTabChamCong.add(pnlThongtinCC, new org.netbeans.lib.awtextra.AbsoluteConstraints(582, 14, 365, 610));

        tabCongPhep.addTab("Chấm Công", pnlTabChamCong);

        pnlTabNghiPhep.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlDanhsachNP.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Danh sách nghỉ phép", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlDanhsachNP.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTimkiemNP.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lblTimkiemNP.setText("Tìm kiếm:");
        pnlDanhsachNP.add(lblTimkiemNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 42, 75, 28));

        txtTimkiemNP.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlDanhsachNP.add(txtTimkiemNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(96, 42, 435, 30));

        tblNghiphep.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã nghỉ phép", "Mã NV", "Loại nghỉ", "Từ ngày", "Đến ngày", "Lý do", "Trạng thái"
            }
        ));
        jScrollPane2.setViewportView(tblNghiphep);

        pnlDanhsachNP.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 84, 518, 460));

        lblTongNP.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTongNP.setText("Tổng số đơn nghỉ: 0");
        pnlDanhsachNP.add(lblTongNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 558, 260, 28));

        pnlTabNghiPhep.add(pnlDanhsachNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 14, 550, 610));

        pnlThongtinNP.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin nghỉ phép", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlThongtinNP.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblMaNVNP.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblMaNVNP.setText("Nhân viên (Mã NV):");
        pnlThongtinNP.add(lblMaNVNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 100, 220, 24));

        txtMaNP.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinNP.add(txtMaNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 62, 325, 30));

        lblLoaiNP.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblLoaiNP.setText("Loại nghỉ phép:");
        pnlThongtinNP.add(lblLoaiNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 164, 200, 24));

        cboMaNVNP.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinNP.add(cboMaNVNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 126, 325, 30));

        lblMaNP.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblMaNP.setText("Mã nghỉ phép:");
        pnlThongtinNP.add(lblMaNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 36, 180, 24));

        cboLoaiNP.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinNP.add(cboLoaiNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 190, 325, 30));

        lblTungay.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTungay.setText("Từ ngày:");
        pnlThongtinNP.add(lblTungay, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 228, 140, 22));

        txtTungay.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinNP.add(txtTungay, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 252, 152, 30));

        lblDenngay.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDenngay.setText("Đến ngày:");
        pnlThongtinNP.add(lblDenngay, new org.netbeans.lib.awtextra.AbsoluteConstraints(191, 228, 140, 22));

        txtDenngay.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinNP.add(txtDenngay, new org.netbeans.lib.awtextra.AbsoluteConstraints(191, 252, 152, 30));

        lblLydo.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblLydo.setText("Lý do:");
        pnlThongtinNP.add(lblLydo, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 290, 140, 22));

        txtLydo.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinNP.add(txtLydo, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 314, 325, 30));

        lblTrangthaiNP.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTrangthaiNP.setText("Trạng thái duyệt:");
        pnlThongtinNP.add(lblTrangthaiNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 352, 200, 22));

        cboTrangthaiNP.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinNP.add(cboTrangthaiNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 376, 325, 30));

        btnLammoiNP.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnLammoiNP.setText("Làm mới");
        pnlThongtinNP.add(btnLammoiNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(188, 474, 155, 36));

        btnThemNP.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnThemNP.setText("Thêm");
        pnlThongtinNP.add(btnThemNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 424, 155, 36));

        btnSuaNP.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnSuaNP.setText("Sửa");
        pnlThongtinNP.add(btnSuaNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(188, 424, 155, 36));

        btnXoaNP.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnXoaNP.setText("Xóa");
        pnlThongtinNP.add(btnXoaNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 474, 155, 36));

        pnlTabNghiPhep.add(pnlThongtinNP, new org.netbeans.lib.awtextra.AbsoluteConstraints(582, 14, 365, 610));

        tabCongPhep.addTab("Nghỉ Phép", pnlTabNghiPhep);

        getContentPane().add(tabCongPhep, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 16, 967, 680));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents


    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new CongVaPhepForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLammoiCC;
    private javax.swing.JButton btnLammoiNP;
    private javax.swing.JButton btnSuaCC;
    private javax.swing.JButton btnSuaNP;
    private javax.swing.JButton btnThemCC;
    private javax.swing.JButton btnThemNP;
    private javax.swing.JButton btnXoaCC;
    private javax.swing.JButton btnXoaNP;
    private javax.swing.JComboBox<String> cboLoaiNP;
    private javax.swing.JComboBox<String> cboMaNVCC;
    private javax.swing.JComboBox<String> cboMaNVNP;
    private javax.swing.JComboBox<String> cboThangCC;
    private javax.swing.JComboBox<String> cboTrangthaiNP;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblDenngay;
    private javax.swing.JLabel lblLoaiNP;
    private javax.swing.JLabel lblLydo;
    private javax.swing.JLabel lblMaCC;
    private javax.swing.JLabel lblMaNP;
    private javax.swing.JLabel lblMaNVCC;
    private javax.swing.JLabel lblMaNVNP;
    private javax.swing.JLabel lblNamCC;
    private javax.swing.JLabel lblNgaycuoituan;
    private javax.swing.JLabel lblNgaythuong;
    private javax.swing.JLabel lblQuydoicong;
    private javax.swing.JLabel lblThangCC;
    private javax.swing.JLabel lblTimkiemCC;
    private javax.swing.JLabel lblTimkiemNP;
    private javax.swing.JLabel lblTongCC;
    private javax.swing.JLabel lblTongNP;
    private javax.swing.JLabel lblTrangthaiNP;
    private javax.swing.JLabel lblTungay;
    private javax.swing.JPanel pnlDanhsachCC;
    private javax.swing.JPanel pnlDanhsachNP;
    private javax.swing.JPanel pnlTabChamCong;
    private javax.swing.JPanel pnlTabNghiPhep;
    private javax.swing.JPanel pnlThongtinCC;
    private javax.swing.JPanel pnlThongtinNP;
    private javax.swing.JTabbedPane tabCongPhep;
    private javax.swing.JTable tblChamcong;
    private javax.swing.JTable tblNghiphep;
    private javax.swing.JTextField txtDenngay;
    private javax.swing.JTextField txtLydo;
    private javax.swing.JTextField txtMaCC;
    private javax.swing.JTextField txtMaNP;
    private javax.swing.JTextField txtNamCC;
    private javax.swing.JTextField txtNgaycuoituan;
    private javax.swing.JTextField txtNgaythuong;
    private javax.swing.JTextField txtTimkiemCC;
    private javax.swing.JTextField txtTimkiemNP;
    private javax.swing.JTextField txtTungay;
    // End of variables declaration//GEN-END:variables
}
