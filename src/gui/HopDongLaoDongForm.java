package gui;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import utils.DBConnection;
import javax.swing.DefaultComboBoxModel;
import java.awt.Color;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;

public class HopDongLaoDongForm extends javax.swing.JFrame {
    private DefaultTableModel modelHD;
    private TableRowSorter<DefaultTableModel> sorterHD;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(HopDongLaoDongForm.class.getName());

    
    public HopDongLaoDongForm() {
        initComponents();
        khoiTaoBang();
        khoiTaoComboBoxVaSuKienLoaiHD();
        caiDatSuKienChonBangVaLamMoi();
        caiDatTimKiemVaLoc();
        caiDatSuKienCRUD();
        lamMoiFormHD();
        loadNhanVienComboBox();
        loadHopDong();
    }
    
    private void caiDatTimKiemVaLoc() {
        sorterHD = new TableRowSorter<>(modelHD);
        tblHopdong.setRowSorter(sorterHD);

        txtTimkiemHD.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                apDungBoLoc();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                apDungBoLoc();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                apDungBoLoc();
            }
        });

        cboLoctrangthaiHD.addActionListener(e -> apDungBoLoc());
    }

    private void apDungBoLoc() {
        String tuKhoa = txtTimkiemHD.getText().trim();
        String trangThaiChon = cboLoctrangthaiHD.getSelectedItem() != null
                ? cboLoctrangthaiHD.getSelectedItem().toString()
                : "Tất cả";

        List<RowFilter<Object, Object>> filters = new ArrayList<>();

        if (!tuKhoa.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(tuKhoa)));
        }

        if (!"Tất cả".equalsIgnoreCase(trangThaiChon)) {
            filters.add(RowFilter.regexFilter("(?i)^" + Pattern.quote(trangThaiChon) + "$", 6));
        }

        sorterHD.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
        lblTongHD.setText("Tổng số hợp đồng: " + tblHopdong.getRowCount());
    }

    private void caiDatSuKienCRUD() {
        btnThemHD.addActionListener(e -> themHopDong());
        btnSuaHD.addActionListener(e -> suaHopDong());
        btnXoaHD.addActionListener(e -> xoaHopDong());
    }

    private String layMaNVHienTai() {
        Object item = cboMaNVHD.getSelectedItem();
        if (item == null) {
            return "";
        }
        String s = item.toString().trim();
        int idx = s.indexOf(" - ");
        return (idx > 0) ? s.substring(0, idx).trim() : s;
    }

    private boolean kiemTraVaLayDuLieu(HopDongData out) {
        String maHD = txtMaHD.getText().trim();
        String maNV = layMaNVHienTai();
        String loaiHD = cboLoaiHD.getSelectedItem() != null ? cboLoaiHD.getSelectedItem().toString().trim() : "";
        String ngayKyStr = txtNgaykyHD.getText().trim();
        String ngayHetHanStr = txtNgayhethanHD.getText().trim();
        String luongRaw = txtLuongthoathuanHD.getText().trim().replace(",", "").replace(".", "");
        String trangThai = cboTrangthaiHD.getSelectedItem() != null ? cboTrangthaiHD.getSelectedItem().toString().trim() : "";

        if (maHD.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã hợp đồng!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            txtMaHD.requestFocus();
            return false;
        }
        if (maNV.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Nhân viên!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        LocalDate ngayKy;
        try {
            ngayKy = LocalDate.parse(ngayKyStr);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Ngày ký phải theo định dạng yyyy-MM-dd (ví dụ 2026-01-15)!",
                    "Sai định dạng ngày", JOptionPane.WARNING_MESSAGE);
            txtNgaykyHD.requestFocus();
            return false;
        }

        boolean khongThoiHan = loaiHD.toLowerCase().contains("không xác định thời hạn");
        LocalDate ngayHetHan = null;
        if (!khongThoiHan) {
            if (ngayHetHanStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập Ngày hết hạn (yyyy-MM-dd)!",
                        "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
                txtNgayhethanHD.requestFocus();
                return false;
            }
            try {
                ngayHetHan = LocalDate.parse(ngayHetHanStr);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Ngày hết hạn phải theo định dạng yyyy-MM-dd!",
                        "Sai định dạng ngày", JOptionPane.WARNING_MESSAGE);
                txtNgayhethanHD.requestFocus();
                return false;
            }
            if (!ngayHetHan.isAfter(ngayKy)) {
                JOptionPane.showMessageDialog(this, "Ngày hết hạn phải sau Ngày ký!",
                        "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
                txtNgayhethanHD.requestFocus();
                return false;
            }
        }

        BigDecimal luong;
        try {
            if (luongRaw.isEmpty()) {
                throw new NumberFormatException();
            }
            luong = new BigDecimal(luongRaw);
            if (luong.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Lương thỏa thuận phải lớn hơn 0!",
                        "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
                txtLuongthoathuanHD.requestFocus();
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Lương thỏa thuận phải là số hợp lệ (ví dụ 15000000)!",
                    "Sai định dạng số", JOptionPane.WARNING_MESSAGE);
            txtLuongthoathuanHD.requestFocus();
            return false;
        }

        out.maHD = maHD;
        out.maNV = maNV;
        out.loaiHD = loaiHD;
        out.ngayKy = ngayKy;
        out.ngayHetHan = ngayHetHan;
        out.luong = luong;
        out.trangThai = trangThai;
        return true;
    }

    private void themHopDong() {
        HopDongData data = new HopDongData();
        if (!kiemTraVaLayDuLieu(data)) {
            return;
        }

        String sql = "INSERT INTO HopDongLaoDong (MaHD, MaNV, LoaiHopDong, NgayKy, NgayHetHan, LuongThoaThuan, TrangThai) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, data.maHD);
            ps.setString(2, data.maNV);
            ps.setString(3, data.loaiHD);
            ps.setDate(4, Date.valueOf(data.ngayKy));
            if (data.ngayHetHan != null) {
                ps.setDate(5, Date.valueOf(data.ngayHetHan));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setBigDecimal(6, data.luong);
            ps.setString(7, data.trangThai);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Thêm hợp đồng thành công!");
            loadHopDong();
            lamMoiFormHD();
        } catch (SQLException e) {
            if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
                JOptionPane.showMessageDialog(this, "Mã hợp đồng '" + data.maHD + "' đã tồn tại!",
                        "Trùng mã", JOptionPane.ERROR_MESSAGE);
            } else if (e.getErrorCode() == 547) {
                JOptionPane.showMessageDialog(this, "Mã nhân viên '" + data.maNV + "' không hợp lệ hoặc vi phạm ràng buộc!",
                        "Lỗi ràng buộc", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi thêm hợp đồng: " + e.getMessage(),
                        "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void suaHopDong() {
        HopDongData data = new HopDongData();
        if (!kiemTraVaLayDuLieu(data)) {
            return;
        }

        String sql = "UPDATE HopDongLaoDong "
                   + "SET MaNV = ?, LoaiHopDong = ?, NgayKy = ?, NgayHetHan = ?, LuongThoaThuan = ?, TrangThai = ? "
                   + "WHERE MaHD = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, data.maNV);
            ps.setString(2, data.loaiHD);
            ps.setDate(3, Date.valueOf(data.ngayKy));
            if (data.ngayHetHan != null) {
                ps.setDate(4, Date.valueOf(data.ngayHetHan));
            } else {
                ps.setNull(4, Types.DATE);
            }
            ps.setBigDecimal(5, data.luong);
            ps.setString(6, data.trangThai);
            ps.setString(7, data.maHD);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Cập nhật hợp đồng thành công!");
                loadHopDong();
                lamMoiFormHD();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy hợp đồng '" + data.maHD + "' để sửa!",
                        "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật hợp đồng: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaHopDong() {
        String maHD = txtMaHD.getText().trim();
        if (maHD.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hoặc nhập Mã hợp đồng cần xóa!",
                    "Chưa chọn bản ghi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa hợp đồng '" + maHD + "' không?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM HopDongLaoDong WHERE MaHD = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maHD);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Xóa hợp đồng thành công!");
                loadHopDong();
                lamMoiFormHD();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy hợp đồng '" + maHD + "' để xóa!",
                        "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi xóa hợp đồng: " + e.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class HopDongData {
        String maHD;
        String maNV;
        String loaiHD;
        LocalDate ngayKy;
        LocalDate ngayHetHan;
        BigDecimal luong;
        String trangThai;
    }
    
    private void caiDatSuKienChonBangVaLamMoi() {
        tblHopdong.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                chonDongHopDong();
            }
        });

        btnLammoiHD.addActionListener(e -> lamMoiFormHD());
    }

    private void lamMoiFormHD() {
        txtMaHD.setText("");
        txtMaHD.setEditable(true);
        if (cboMaNVHD.getItemCount() > 0) {
            cboMaNVHD.setSelectedIndex(0);
        }
        if (cboLoaiHD.getItemCount() > 0) {
            cboLoaiHD.setSelectedIndex(0);
        }
        txtNgaykyHD.setText(LocalDate.now().toString());
        txtNgayhethanHD.setText("");
        txtLuongthoathuanHD.setText("");
        if (cboTrangthaiHD.getItemCount() > 0) {
            cboTrangthaiHD.setSelectedIndex(0);
        }
        capNhatTrangThaiNgayHetHan();
        lblCanhbaohanHD.setText("Trạng thái hạn: Chưa chọn hợp đồng");
        lblCanhbaohanHD.setForeground(new Color(100, 116, 139));
        tblHopdong.clearSelection();
        txtMaHD.requestFocus();
    }

    private void chonDongHopDong() {
        int viewRow = tblHopdong.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = tblHopdong.convertRowIndexToModel(viewRow);

        String maHD = String.valueOf(modelHD.getValueAt(modelRow, 0));
        String maNV = String.valueOf(modelHD.getValueAt(modelRow, 1));
        String loaiHD = String.valueOf(modelHD.getValueAt(modelRow, 2));
        String ngayKy = String.valueOf(modelHD.getValueAt(modelRow, 3));
        String ngayHetHan = String.valueOf(modelHD.getValueAt(modelRow, 4));
        String luongStr = String.valueOf(modelHD.getValueAt(modelRow, 5)).replace(",", "").replace(".", "").trim();
        String trangThai = String.valueOf(modelHD.getValueAt(modelRow, 6));

        txtMaHD.setText(maHD);
        txtMaHD.setEditable(false);
        chonNhanVienTheoMa(maNV);
        cboLoaiHD.setSelectedItem(loaiHD);
        capNhatTrangThaiNgayHetHan();
        txtNgaykyHD.setText(ngayKy);
        if (txtNgayhethanHD.isEditable()) {
            txtNgayhethanHD.setText(ngayHetHan);
        } else {
            txtNgayhethanHD.setText("");
        }
        txtLuongthoathuanHD.setText(luongStr);
        cboTrangthaiHD.setSelectedItem(trangThai);

        hienThiCanhBaoHan(loaiHD, ngayHetHan);
    }

    private void chonNhanVienTheoMa(String maNV) {
        if (maNV == null) {
            return;
        }
        for (int i = 0; i < cboMaNVHD.getItemCount(); i++) {
            String item = cboMaNVHD.getItemAt(i);
            if (item.equals(maNV) || item.startsWith(maNV + " - ")) {
                cboMaNVHD.setSelectedIndex(i);
                return;
            }
        }
    }

    private void hienThiCanhBaoHan(String loaiHD, String ngayHetHanStr) {
        if (loaiHD != null && loaiHD.toLowerCase().contains("không xác định thời hạn")) {
            lblCanhbaohanHD.setText("Trạng thái hạn: Hợp đồng không xác định thời hạn");
            lblCanhbaohanHD.setForeground(new Color(25, 135, 84));
            return;
        }

        if (ngayHetHanStr == null || ngayHetHanStr.trim().isEmpty()) {
            lblCanhbaohanHD.setText("Trạng thái hạn: Chưa có ngày hết hạn");
            lblCanhbaohanHD.setForeground(new Color(100, 116, 139));
            return;
        }

        try {
            LocalDate hetHan = LocalDate.parse(ngayHetHanStr.trim());
            long soNgayConLai = ChronoUnit.DAYS.between(LocalDate.now(), hetHan);

            if (soNgayConLai < 0) {
                lblCanhbaohanHD.setText("Đã quá hạn " + Math.abs(soNgayConLai) + " ngày — Cần gia hạn/thanh lý!");
                lblCanhbaohanHD.setForeground(new Color(220, 53, 69));
            } else if (soNgayConLai <= 30) {
                lblCanhbaohanHD.setText("Sắp hết hạn (còn " + soNgayConLai + " ngày)!");
                lblCanhbaohanHD.setForeground(new Color(217, 119, 6));
            } else {
                lblCanhbaohanHD.setText("Còn hiệu lực (còn " + soNgayConLai + " ngày)");
                lblCanhbaohanHD.setForeground(new Color(25, 135, 84));
            }
        } catch (DateTimeParseException ex) {
            lblCanhbaohanHD.setText("Trạng thái hạn: Định dạng ngày hết hạn chưa chuẩn");
            lblCanhbaohanHD.setForeground(new Color(100, 116, 139));
        }
    }
    
    private void khoiTaoComboBoxVaSuKienLoaiHD() {
        cboLoaiHD.setModel(new DefaultComboBoxModel<>(new String[]{
            "Hợp đồng thử việc",
            "Hợp đồng xác định thời hạn (12 tháng)",
            "Hợp đồng xác định thời hạn (36 tháng)",
            "Hợp đồng không xác định thời hạn"
        }));

        cboTrangthaiHD.setModel(new DefaultComboBoxModel<>(new String[]{
            "Đang hiệu lực",
            "Sắp hết hạn",
            "Hết hạn",
            "Đã thanh lý"
        }));

        cboLoaiHD.addActionListener(e -> capNhatTrangThaiNgayHetHan());
        capNhatTrangThaiNgayHetHan();
    }

    private void capNhatTrangThaiNgayHetHan() {
        Object loaiObj = cboLoaiHD.getSelectedItem();
        String loai = loaiObj != null ? loaiObj.toString() : "";
        boolean khongThoiHan = loai.toLowerCase().contains("không xác định thời hạn");

        if (khongThoiHan) {
            txtNgayhethanHD.setText("");
            txtNgayhethanHD.setEditable(false);
            txtNgayhethanHD.setBackground(new Color(238, 240, 243));
        } else {
            txtNgayhethanHD.setEditable(true);
            txtNgayhethanHD.setBackground(Color.WHITE);
        }
    }
    
    private void khoiTaoBang() {
        modelHD = (DefaultTableModel) tblHopdong.getModel();
        modelHD.setRowCount(0);
    }

    private void loadNhanVienComboBox() {
        cboMaNVHD.removeAllItems();
        String sql = "SELECT MaNV, HoTen FROM NhanVien ORDER BY MaNV";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String maNV = rs.getString("MaNV");
                String hoTen = rs.getString("HoTen");
                cboMaNVHD.addItem(maNV + " - " + hoTen);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách nhân viên: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadHopDong() {
        modelHD.setRowCount(0);
        String sql = "SELECT MaHD, MaNV, LoaiHopDong, NgayKy, NgayHetHan, LuongThoaThuan, TrangThai "
                   + "FROM HopDongLaoDong ORDER BY NgayKy DESC, MaHD DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            DecimalFormat df = new DecimalFormat("#,###");
            while (rs.next()) {
                String ngayHetHanStr = rs.getDate("NgayHetHan") != null
                        ? rs.getDate("NgayHetHan").toString()
                        : "";
                BigDecimal luong = rs.getBigDecimal("LuongThoaThuan");
                String luongStr = luong != null ? df.format(luong) : "0";

                Object[] row = {
                    rs.getString("MaHD"),
                    rs.getString("MaNV"),
                    rs.getString("LoaiHopDong"),
                    rs.getDate("NgayKy").toString(),
                    ngayHetHanStr,
                    luongStr,
                    rs.getString("TrangThai")
                };
                modelHD.addRow(row);
            }
            lblTongHD.setText("Tổng số hợp đồng: " + modelHD.getRowCount());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách hợp đồng: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTieude = new javax.swing.JLabel();
        pnlDanhsachHD = new javax.swing.JPanel();
        lblTimkiemHD = new javax.swing.JLabel();
        txtTimkiemHD = new javax.swing.JTextField();
        lblLoctrangthaiHD = new javax.swing.JLabel();
        cboLoctrangthaiHD = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblHopdong = new javax.swing.JTable();
        lblTongHD = new javax.swing.JLabel();
        pnlThongtinHD = new javax.swing.JPanel();
        lblLuongthoathuanHD = new javax.swing.JLabel();
        lblLoaiHD = new javax.swing.JLabel();
        txtLuongthoathuanHD = new javax.swing.JTextField();
        cboMaNVHD = new javax.swing.JComboBox<>();
        lblMaHD = new javax.swing.JLabel();
        cboLoaiHD = new javax.swing.JComboBox<>();
        lblMaNVHD = new javax.swing.JLabel();
        txtMaHD = new javax.swing.JTextField();
        lblNgaykyHD = new javax.swing.JLabel();
        txtNgaykyHD = new javax.swing.JTextField();
        lblNgayhethanHD = new javax.swing.JLabel();
        txtNgayhethanHD = new javax.swing.JTextField();
        lblTrangthaiHD = new javax.swing.JLabel();
        cboTrangthaiHD = new javax.swing.JComboBox<>();
        lblCanhbaohanHD = new javax.swing.JLabel();
        btnLammoiHD = new javax.swing.JButton();
        btnThemHD = new javax.swing.JButton();
        btnSuaHD = new javax.swing.JButton();
        btnXoaHD = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Quản lý Hợp đồng lao động");
        setMinimumSize(new java.awt.Dimension(980, 650));
        setPreferredSize(new java.awt.Dimension(980, 680));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTieude.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTieude.setForeground(new java.awt.Color(0, 0, 102));
        lblTieude.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTieude.setText("QUẢN LÝ HỢP ĐỒNG LAO ĐỘNG");
        getContentPane().add(lblTieude, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 10, 860, 28));

        pnlDanhsachHD.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Danh sách hợp đồng", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlDanhsachHD.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTimkiemHD.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTimkiemHD.setText("Tìm kiếm:");
        pnlDanhsachHD.add(lblTimkiemHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 28, 65, 26));

        txtTimkiemHD.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlDanhsachHD.add(txtTimkiemHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 28, 245, 28));

        lblLoctrangthaiHD.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblLoctrangthaiHD.setText("Trạng thái:");
        pnlDanhsachHD.add(lblLoctrangthaiHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(335, 28, 68, 26));

        cboLoctrangthaiHD.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cboLoctrangthaiHD.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Đang hiệu lực", "Sắp hết hạn", "Hết hạn", "Đã thanh lý" }));
        pnlDanhsachHD.add(cboLoctrangthaiHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(403, 28, 143, 28));

        tblHopdong.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã HĐ", "Mã NV", "Loại HĐ", "Ngày ký", "Ngày hết hạn", "Lương thỏa thuận", "Trạng thái"
            }
        ));
        jScrollPane1.setViewportView(tblHopdong);

        pnlDanhsachHD.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 66, 532, 442));

        lblTongHD.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTongHD.setText("Tổng số hợp đồng: 0");
        pnlDanhsachHD.add(lblTongHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 516, 250, 24));

        getContentPane().add(pnlDanhsachHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 44, 560, 555));

        pnlThongtinHD.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin hợp đồng", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlThongtinHD.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblLuongthoathuanHD.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblLuongthoathuanHD.setText("Lương thỏa thuận: ");
        pnlThongtinHD.add(lblLuongthoathuanHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 242, 115, 24));

        lblLoaiHD.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblLoaiHD.setText("Loại hợp đồng:");
        pnlThongtinHD.add(lblLoaiHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 116, 115, 24));

        txtLuongthoathuanHD.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinHD.add(txtLuongthoathuanHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 240, 220, 28));

        cboMaNVHD.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cboMaNVHD.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlThongtinHD.add(cboMaNVHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 72, 220, 28));

        lblMaHD.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMaHD.setText("Mã hợp đồng:");
        pnlThongtinHD.add(lblMaHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 32, 115, 24));

        cboLoaiHD.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cboLoaiHD.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlThongtinHD.add(cboLoaiHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 114, 220, 28));

        lblMaNVHD.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMaNVHD.setText("Mã nhân viên:");
        pnlThongtinHD.add(lblMaNVHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 74, 115, 24));

        txtMaHD.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinHD.add(txtMaHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 30, 220, 28));

        lblNgaykyHD.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNgaykyHD.setText("Ngày ký:");
        pnlThongtinHD.add(lblNgaykyHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 158, 115, 24));

        txtNgaykyHD.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinHD.add(txtNgaykyHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 156, 220, 28));

        lblNgayhethanHD.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNgayhethanHD.setText("Ngày hết hạn:");
        pnlThongtinHD.add(lblNgayhethanHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 200, 115, 24));

        txtNgayhethanHD.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        pnlThongtinHD.add(txtNgayhethanHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 198, 220, 28));

        lblTrangthaiHD.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTrangthaiHD.setText("Trạng thái:");
        pnlThongtinHD.add(lblTrangthaiHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 284, 115, 24));

        cboTrangthaiHD.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlThongtinHD.add(cboTrangthaiHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 282, 220, 28));

        lblCanhbaohanHD.setText("Trạng thái hạn: Chưa chọn hợp đồng");
        pnlThongtinHD.add(lblCanhbaohanHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 324, 340, 24));

        btnLammoiHD.setBackground(new java.awt.Color(0, 0, 102));
        btnLammoiHD.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLammoiHD.setForeground(new java.awt.Color(255, 255, 255));
        btnLammoiHD.setText("Làm mới");
        pnlThongtinHD.add(btnLammoiHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(194, 425, 150, 36));

        btnThemHD.setBackground(new java.awt.Color(0, 0, 102));
        btnThemHD.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnThemHD.setForeground(new java.awt.Color(255, 255, 255));
        btnThemHD.setText("Thêm");
        pnlThongtinHD.add(btnThemHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 375, 150, 36));

        btnSuaHD.setBackground(new java.awt.Color(0, 0, 102));
        btnSuaHD.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSuaHD.setForeground(new java.awt.Color(255, 255, 255));
        btnSuaHD.setText("Sửa");
        pnlThongtinHD.add(btnSuaHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(194, 375, 150, 36));

        btnXoaHD.setBackground(new java.awt.Color(0, 0, 102));
        btnXoaHD.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnXoaHD.setForeground(new java.awt.Color(255, 255, 255));
        btnXoaHD.setText("Xóa");
        pnlThongtinHD.add(btnXoaHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 425, 150, 36));

        getContentPane().add(pnlThongtinHD, new org.netbeans.lib.awtextra.AbsoluteConstraints(588, 44, 374, 555));

        pack();
    }// </editor-fold>//GEN-END:initComponents


    public static void main(String args[]) {        
        java.awt.EventQueue.invokeLater(() -> new HopDongLaoDongForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLammoiHD;
    private javax.swing.JButton btnSuaHD;
    private javax.swing.JButton btnThemHD;
    private javax.swing.JButton btnXoaHD;
    private javax.swing.JComboBox<String> cboLoaiHD;
    private javax.swing.JComboBox<String> cboLoctrangthaiHD;
    private javax.swing.JComboBox<String> cboMaNVHD;
    private javax.swing.JComboBox<String> cboTrangthaiHD;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCanhbaohanHD;
    private javax.swing.JLabel lblLoaiHD;
    private javax.swing.JLabel lblLoctrangthaiHD;
    private javax.swing.JLabel lblLuongthoathuanHD;
    private javax.swing.JLabel lblMaHD;
    private javax.swing.JLabel lblMaNVHD;
    private javax.swing.JLabel lblNgayhethanHD;
    private javax.swing.JLabel lblNgaykyHD;
    private javax.swing.JLabel lblTieude;
    private javax.swing.JLabel lblTimkiemHD;
    private javax.swing.JLabel lblTongHD;
    private javax.swing.JLabel lblTrangthaiHD;
    private javax.swing.JPanel pnlDanhsachHD;
    private javax.swing.JPanel pnlThongtinHD;
    private javax.swing.JTable tblHopdong;
    private javax.swing.JTextField txtLuongthoathuanHD;
    private javax.swing.JTextField txtMaHD;
    private javax.swing.JTextField txtNgayhethanHD;
    private javax.swing.JTextField txtNgaykyHD;
    private javax.swing.JTextField txtTimkiemHD;
    // End of variables declaration//GEN-END:variables
}
