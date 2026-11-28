package gui;
import javax.swing.JOptionPane;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import utils.DBConnection;
import gui.UserSession;

public class NhanVienCaNhanForm extends javax.swing.JFrame {    
    private javax.swing.JButton btnDoimatkhau;
    private javax.swing.JComboBox<String> cmbKyLuong;
    private boolean isLoadingKyLuong = false;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(NhanVienCaNhanForm.class.getName());

    public NhanVienCaNhanForm() {
        initComponents();
        initCustomControls();
        setLocationRelativeTo(null);
        hienThiTaiKhoanDangNhap();
        loadThongTinCaNhan();
        loadDanhSachKyLuong();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTieudechinh = new javax.swing.JLabel();
        lblTaikhoanhientai = new javax.swing.JLabel();
        btnDangxuat = new javax.swing.JButton();
        pnlThongtincanhan = new javax.swing.JPanel();
        lblTrangthai = new javax.swing.JLabel();
        lblMaNV = new javax.swing.JLabel();
        lblHoten = new javax.swing.JLabel();
        lblGioitinh = new javax.swing.JLabel();
        lblNgaysinh = new javax.swing.JLabel();
        lblSDT = new javax.swing.JLabel();
        lblEmail = new javax.swing.JLabel();
        lblPhongban = new javax.swing.JLabel();
        lblChucvu = new javax.swing.JLabel();
        txtTrangthai = new javax.swing.JTextField();
        txtMaNV = new javax.swing.JTextField();
        txtHoten = new javax.swing.JTextField();
        txtGioitinh = new javax.swing.JTextField();
        txtNgaysinh = new javax.swing.JTextField();
        txtSDT = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        txtPhongban = new javax.swing.JTextField();
        txtChucvu = new javax.swing.JTextField();
        pnlThongtinluong = new javax.swing.JPanel();
        lblGhichu = new javax.swing.JLabel();
        lblThangnam = new javax.swing.JLabel();
        lblLuongcoban = new javax.swing.JLabel();
        lblTienthuong = new javax.swing.JLabel();
        lblTienphat = new javax.swing.JLabel();
        lblKhautruBH = new javax.swing.JLabel();
        lblThuclinh = new javax.swing.JLabel();
        txtGhichu = new javax.swing.JTextField();
        txtThangnam = new javax.swing.JTextField();
        txtLuongcoban = new javax.swing.JTextField();
        txtTienthuong = new javax.swing.JTextField();
        txtTienphat = new javax.swing.JTextField();
        txtKhautruBH = new javax.swing.JTextField();
        txtThuclinh = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Thông Tin Cá Nhân & Lương - Nhân Viên");
        setBackground(new java.awt.Color(241, 245, 249));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlHeader.setBackground(new java.awt.Color(15, 23, 42));
        pnlHeader.setForeground(new java.awt.Color(255, 255, 255));
        pnlHeader.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTieudechinh.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTieudechinh.setForeground(new java.awt.Color(255, 255, 255));
        lblTieudechinh.setText("THÔNG TIN CÁ NHÂN & LƯƠNG");
        pnlHeader.add(lblTieudechinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 16, 420, 34));

        lblTaikhoanhientai.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTaikhoanhientai.setForeground(new java.awt.Color(203, 213, 225));
        lblTaikhoanhientai.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTaikhoanhientai.setText("Tài khoản: ...");
        pnlHeader.add(lblTaikhoanhientai, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 22, 315, 24));

        btnDangxuat.setBackground(new java.awt.Color(220, 38, 38));
        btnDangxuat.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnDangxuat.setForeground(new java.awt.Color(255, 255, 255));
        btnDangxuat.setText("Đăng xuất");
        btnDangxuat.addActionListener(this::btnDangxuatActionPerformed);
        pnlHeader.add(btnDangxuat, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 17, 106, 34));

        getContentPane().add(pnlHeader, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 920, 68));

        pnlThongtincanhan.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin cá nhân", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 15), new java.awt.Color(15, 23, 42))); // NOI18N
        pnlThongtincanhan.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTrangthai.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTrangthai.setForeground(new java.awt.Color(51, 65, 85));
        lblTrangthai.setText("Trạng thái:");
        pnlThongtincanhan.add(lblTrangthai, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 365, 115, 28));

        lblMaNV.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMaNV.setForeground(new java.awt.Color(51, 65, 85));
        lblMaNV.setText("Mã nhân viên:");
        pnlThongtincanhan.add(lblMaNV, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 29, 115, 28));

        lblHoten.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblHoten.setForeground(new java.awt.Color(51, 65, 85));
        lblHoten.setText("Họ và tên:");
        pnlThongtincanhan.add(lblHoten, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 71, 115, 28));

        lblGioitinh.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblGioitinh.setForeground(new java.awt.Color(51, 65, 85));
        lblGioitinh.setText("Giới tính:");
        pnlThongtincanhan.add(lblGioitinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 113, 115, 28));

        lblNgaysinh.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNgaysinh.setForeground(new java.awt.Color(51, 65, 85));
        lblNgaysinh.setText("Ngày sinh:");
        pnlThongtincanhan.add(lblNgaysinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 155, 115, 28));

        lblSDT.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblSDT.setForeground(new java.awt.Color(51, 65, 85));
        lblSDT.setText("Số điện thoại:");
        pnlThongtincanhan.add(lblSDT, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 197, 115, 28));

        lblEmail.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblEmail.setForeground(new java.awt.Color(51, 65, 85));
        lblEmail.setText("Email:");
        pnlThongtincanhan.add(lblEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 239, 115, 28));

        lblPhongban.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPhongban.setForeground(new java.awt.Color(51, 65, 85));
        lblPhongban.setText("Phòng ban:");
        pnlThongtincanhan.add(lblPhongban, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 281, 115, 28));

        lblChucvu.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblChucvu.setForeground(new java.awt.Color(51, 65, 85));
        lblChucvu.setText("Chức vụ:");
        pnlThongtincanhan.add(lblChucvu, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 323, 115, 28));

        txtTrangthai.setEditable(false);
        txtTrangthai.setBackground(new java.awt.Color(248, 250, 252));
        txtTrangthai.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTrangthai.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtincanhan.add(txtTrangthai, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 364, 265, 30));

        txtMaNV.setEditable(false);
        txtMaNV.setBackground(new java.awt.Color(248, 250, 252));
        txtMaNV.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtMaNV.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtincanhan.add(txtMaNV, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 28, 265, 30));

        txtHoten.setEditable(false);
        txtHoten.setBackground(new java.awt.Color(248, 250, 252));
        txtHoten.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtHoten.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtincanhan.add(txtHoten, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 70, 265, 30));

        txtGioitinh.setEditable(false);
        txtGioitinh.setBackground(new java.awt.Color(248, 250, 252));
        txtGioitinh.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtGioitinh.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtincanhan.add(txtGioitinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 112, 265, 30));

        txtNgaysinh.setEditable(false);
        txtNgaysinh.setBackground(new java.awt.Color(248, 250, 252));
        txtNgaysinh.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNgaysinh.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtincanhan.add(txtNgaysinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 154, 265, 30));

        txtSDT.setEditable(false);
        txtSDT.setBackground(new java.awt.Color(248, 250, 252));
        txtSDT.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtSDT.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtincanhan.add(txtSDT, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 196, 265, 30));

        txtEmail.setEditable(false);
        txtEmail.setBackground(new java.awt.Color(248, 250, 252));
        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtEmail.setForeground(new java.awt.Color(15, 23, 42));
        txtEmail.addActionListener(this::txtEmailActionPerformed);
        pnlThongtincanhan.add(txtEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 238, 265, 30));

        txtPhongban.setEditable(false);
        txtPhongban.setBackground(new java.awt.Color(248, 250, 252));
        txtPhongban.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtPhongban.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtincanhan.add(txtPhongban, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 280, 265, 30));

        txtChucvu.setEditable(false);
        txtChucvu.setBackground(new java.awt.Color(248, 250, 252));
        txtChucvu.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtChucvu.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtincanhan.add(txtChucvu, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 322, 265, 30));

        getContentPane().add(pnlThongtincanhan, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 84, 430, 446));

        pnlThongtinluong.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin lương & thực lĩnh", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 15), new java.awt.Color(15, 23, 42))); // NOI18N
        pnlThongtinluong.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblGhichu.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblGhichu.setForeground(new java.awt.Color(51, 65, 85));
        lblGhichu.setText("Ghi chú:");
        pnlThongtinluong.add(lblGhichu, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 293, 120, 28));

        lblThangnam.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblThangnam.setForeground(new java.awt.Color(51, 65, 85));
        lblThangnam.setText("Kỳ lương:");
        pnlThongtinluong.add(lblThangnam, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 29, 120, 28));

        lblLuongcoban.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblLuongcoban.setForeground(new java.awt.Color(51, 65, 85));
        lblLuongcoban.setText("Lương cơ bản:");
        pnlThongtinluong.add(lblLuongcoban, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 71, 120, 28));

        lblTienthuong.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTienthuong.setForeground(new java.awt.Color(51, 65, 85));
        lblTienthuong.setText("Tiền thưởng:");
        pnlThongtinluong.add(lblTienthuong, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 113, 120, 28));

        lblTienphat.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTienphat.setForeground(new java.awt.Color(51, 65, 85));
        lblTienphat.setText("Tiền phạt:");
        pnlThongtinluong.add(lblTienphat, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 155, 120, 28));

        lblKhautruBH.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblKhautruBH.setForeground(new java.awt.Color(51, 65, 85));
        lblKhautruBH.setText("Khấu trừ BH:");
        pnlThongtinluong.add(lblKhautruBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 197, 120, 28));

        lblThuclinh.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblThuclinh.setForeground(new java.awt.Color(51, 65, 85));
        lblThuclinh.setText("Thực lĩnh:");
        pnlThongtinluong.add(lblThuclinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 245, 120, 28));

        txtGhichu.setEditable(false);
        txtGhichu.setBackground(new java.awt.Color(248, 250, 252));
        txtGhichu.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtGhichu.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtinluong.add(txtGhichu, new org.netbeans.lib.awtextra.AbsoluteConstraints(145, 292, 260, 30));

        txtThangnam.setEditable(false);
        txtThangnam.setBackground(new java.awt.Color(248, 250, 252));
        txtThangnam.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtThangnam.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtinluong.add(txtThangnam, new org.netbeans.lib.awtextra.AbsoluteConstraints(145, 28, 260, 30));

        txtLuongcoban.setEditable(false);
        txtLuongcoban.setBackground(new java.awt.Color(248, 250, 252));
        txtLuongcoban.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtLuongcoban.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtinluong.add(txtLuongcoban, new org.netbeans.lib.awtextra.AbsoluteConstraints(145, 70, 260, 30));

        txtTienthuong.setEditable(false);
        txtTienthuong.setBackground(new java.awt.Color(248, 250, 252));
        txtTienthuong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTienthuong.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtinluong.add(txtTienthuong, new org.netbeans.lib.awtextra.AbsoluteConstraints(145, 112, 260, 30));

        txtTienphat.setEditable(false);
        txtTienphat.setBackground(new java.awt.Color(248, 250, 252));
        txtTienphat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTienphat.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtinluong.add(txtTienphat, new org.netbeans.lib.awtextra.AbsoluteConstraints(145, 154, 260, 30));

        txtKhautruBH.setEditable(false);
        txtKhautruBH.setBackground(new java.awt.Color(248, 250, 252));
        txtKhautruBH.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtKhautruBH.setForeground(new java.awt.Color(15, 23, 42));
        pnlThongtinluong.add(txtKhautruBH, new org.netbeans.lib.awtextra.AbsoluteConstraints(145, 196, 260, 30));

        txtThuclinh.setEditable(false);
        txtThuclinh.setBackground(new java.awt.Color(240, 253, 244));
        txtThuclinh.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        txtThuclinh.setForeground(new java.awt.Color(21, 128, 61));
        pnlThongtinluong.add(txtThuclinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(145, 242, 260, 30));

        getContentPane().add(pnlThongtinluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(466, 84, 434, 446));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEmailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEmailActionPerformed

    private void btnDangxuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDangxuatActionPerformed
        int chon = JOptionPane.showConfirmDialog(
        this,
        "Bạn có chắc muốn đăng xuất khỏi hệ thống?",
        "Xác nhận đăng xuất",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.QUESTION_MESSAGE
        );

        if (chon == JOptionPane.YES_OPTION) {
            UserSession.clear();
            LoginForm loginForm = new LoginForm();
            loginForm.setLocationRelativeTo(null);
            loginForm.setVisible(true);
            this.dispose();
        }
    }//GEN-LAST:event_btnDangxuatActionPerformed
    
    private void hienThiTaiKhoanDangNhap() {
        String tenDN = UserSession.getTenDangNhap();
        String quyen = UserSession.getQuyenHan();

        if (tenDN != null && !tenDN.trim().isEmpty()) {
            lblTaikhoanhientai.setText("Tài khoản: " + tenDN
                    + (quyen != null && !quyen.trim().isEmpty() ? " (" + quyen + ")" : ""));
        } else {
            lblTaikhoanhientai.setText("Tài khoản: Chưa đăng nhập");
        }
    }
    
    private void loadThongTinCaNhan() {
        String maNV = UserSession.getMaNV();
        if (maNV == null || maNV.trim().isEmpty()) {
            txtMaNV.setText(UserSession.getTenDangNhap() != null ? UserSession.getTenDangNhap() : "");
            txtHoten.setText("Chưa liên kết mã nhân viên (MaNV)");
            return;
        }

        String sql = "SELECT MaNV, HoTen, GioiTinh, NgaySinh, SDT, Email, MaPB, MaCV, TrangThai "
                   + "FROM NhanVien WHERE MaNV = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtMaNV.setText(rs.getString("MaNV"));
                    txtHoten.setText(rs.getString("HoTen"));
                    txtGioitinh.setText(rs.getString("GioiTinh"));

                    java.sql.Date ngaySinh = rs.getDate("NgaySinh");
                    if (ngaySinh != null) {
                        txtNgaysinh.setText(new SimpleDateFormat("dd/MM/yyyy").format(ngaySinh));
                    } else {
                        txtNgaysinh.setText("");
                    }

                    txtSDT.setText(rs.getString("SDT"));
                    txtEmail.setText(rs.getString("Email"));
                    txtPhongban.setText(rs.getString("MaPB"));
                    txtChucvu.setText(rs.getString("MaCV"));
                    txtTrangthai.setText(rs.getString("TrangThai"));
                } else {
                    txtMaNV.setText(maNV);
                    txtHoten.setText("Không tìm thấy hồ sơ nhân viên");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải thông tin cá nhân: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private void initCustomControls() {
        btnDoimatkhau = new javax.swing.JButton();
        btnDoimatkhau.setBackground(new java.awt.Color(30, 64, 175));
        btnDoimatkhau.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnDoimatkhau.setForeground(new java.awt.Color(255, 255, 255));
        btnDoimatkhau.setText("Đổi mật khẩu");
        btnDoimatkhau.addActionListener(evt -> doiMatKhau());

        lblTaikhoanhientai.setBounds(340, 22, 315, 24);
        pnlHeader.add(btnDoimatkhau, new org.netbeans.lib.awtextra.AbsoluteConstraints(665, 17, 118, 34));
        btnDangxuat.setBounds(790, 17, 106, 34);

        cmbKyLuong = new javax.swing.JComboBox<>();
        cmbKyLuong.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbKyLuong.setForeground(new java.awt.Color(15, 23, 42));
        cmbKyLuong.addActionListener(evt -> {
            if (!isLoadingKyLuong && cmbKyLuong.getSelectedItem() != null) {
                loadLuongTheoKy(cmbKyLuong.getSelectedItem().toString());
            }
        });

        txtThangnam.setVisible(false);
        pnlThongtinluong.add(cmbKyLuong, new org.netbeans.lib.awtextra.AbsoluteConstraints(145, 28, 260, 30));

        pnlHeader.revalidate();
        pnlHeader.repaint();
        pnlThongtinluong.revalidate();
        pnlThongtinluong.repaint();
    }

    private void loadDanhSachKyLuong() {
        String maNV = UserSession.getMaNV();
        isLoadingKyLuong = true;
        cmbKyLuong.removeAllItems();

        if (maNV == null || maNV.trim().isEmpty()) {
            cmbKyLuong.addItem("Chưa có dữ liệu");
            setLuongMacDinh("0");
            isLoadingKyLuong = false;
            return;
        }

        String sql = "SELECT ThangNam FROM dbo.BangLuong WHERE MaNV = ? ORDER BY ThangNam DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                boolean coKyLuong = false;
                while (rs.next()) {
                    cmbKyLuong.addItem(rs.getString("ThangNam"));
                    coKyLuong = true;
                }

                if (!coKyLuong) {
                    cmbKyLuong.addItem("Chưa có bảng lương");
                    setLuongMacDinh("0");
                } else {
                    String kyDauTien = cmbKyLuong.getItemAt(0);
                    cmbKyLuong.setSelectedIndex(0);
                    loadLuongTheoKy(kyDauTien);
                }
            }
        } catch (Exception e) {
            cmbKyLuong.addItem("Lỗi tải kỳ lương");
            setLuongMacDinh("0");
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải lịch sử kỳ lương: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        } finally {
            isLoadingKyLuong = false;
        }
    }

    private void loadLuongTheoKy(String thangNam) {
        String maNV = UserSession.getMaNV();
        if (maNV == null || maNV.trim().isEmpty() || thangNam == null) {
            setLuongMacDinh("0");
            return;
        }

        String sql = "SELECT ThangNam, LuongCoBan, TienThuong, TienPhat, KhauTruBH, ThucLinh, GhiChu "
                   + "FROM dbo.BangLuong WHERE MaNV = ? AND ThangNam = ?";

        java.text.DecimalFormat df = new java.text.DecimalFormat("#,##0.##");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maNV);
            ps.setString(2, thangNam);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtThangnam.setText(rs.getString("ThangNam"));
                    txtLuongcoban.setText(df.format(rs.getBigDecimal("LuongCoBan")));
                    txtTienthuong.setText(df.format(rs.getBigDecimal("TienThuong")));
                    txtTienphat.setText(df.format(rs.getBigDecimal("TienPhat")));
                    txtKhautruBH.setText(df.format(rs.getBigDecimal("KhauTruBH")));
                    txtThuclinh.setText(df.format(rs.getBigDecimal("ThucLinh")) + " VNĐ");
                    String ghiChu = rs.getString("GhiChu");
                    txtGhichu.setText(ghiChu != null ? ghiChu : "");
                } else {
                    setLuongMacDinh("0");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải thông tin lương: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void setLuongMacDinh(String giaTri) {
        txtThangnam.setText("");
        txtLuongcoban.setText(giaTri);
        txtTienthuong.setText(giaTri);
        txtTienphat.setText(giaTri);
        txtKhautruBH.setText(giaTri);
        txtThuclinh.setText(giaTri + " VNĐ");
        txtGhichu.setText("");
    }

    private void doiMatKhau() {
        String tenDN = UserSession.getTenDangNhap();
        if (tenDN == null || tenDN.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không xác định được tài khoản đang đăng nhập!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        javax.swing.JPasswordField pfCu = new javax.swing.JPasswordField();
        javax.swing.JPasswordField pfMoi = new javax.swing.JPasswordField();
        javax.swing.JPasswordField pfXacNhan = new javax.swing.JPasswordField();

        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.GridLayout(3, 2, 8, 8));
        panel.add(new javax.swing.JLabel("Mật khẩu hiện tại:"));
        panel.add(pfCu);
        panel.add(new javax.swing.JLabel("Mật khẩu mới:"));
        panel.add(pfMoi);
        panel.add(new javax.swing.JLabel("Xác nhận mật khẩu mới:"));
        panel.add(pfXacNhan);

        int kq = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Đổi mật khẩu (" + tenDN + ")",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (kq != JOptionPane.OK_OPTION) {
            return;
        }

        String matKhauCu = new String(pfCu.getPassword()).trim();
        String matKhauMoi = new String(pfMoi.getPassword()).trim();
        String xacNhan = new String(pfXacNhan.getPassword()).trim();

        if (matKhauCu.isEmpty() || matKhauMoi.isEmpty() || xacNhan.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập đầy đủ cả 3 ô mật khẩu!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!matKhauMoi.equals(xacNhan)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Mật khẩu mới và xác nhận mật khẩu không khớp!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (matKhauMoi.length() < 4) {
            JOptionPane.showMessageDialog(
                    this,
                    "Mật khẩu mới nên có ít nhất 4 ký tự!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String sqlCheck = "SELECT COUNT(*) FROM dbo.TaiKhoan WHERE TenDangNhap = ? AND MatKhau = ?";
        String sqlUpdate = "UPDATE dbo.TaiKhoan SET MatKhau = ? WHERE TenDangNhap = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {

            psCheck.setString(1, tenDN);
            psCheck.setString(2, matKhauCu);

            try (ResultSet rs = psCheck.executeQuery()) {
                if (!rs.next() || rs.getInt(1) == 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Mật khẩu hiện tại không đúng!",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }
            }

            try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                psUpdate.setString(1, matKhauMoi);
                psUpdate.setString(2, tenDN);
                int updated = psUpdate.executeUpdate();
                if (updated > 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Đổi mật khẩu thành công! Lần đăng nhập sau hãy dùng mật khẩu mới."
                    );
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi đổi mật khẩu: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    
    
    public static void main(String args[]) {        
        java.awt.EventQueue.invokeLater(() -> new NhanVienCaNhanForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDangxuat;
    private javax.swing.JLabel lblChucvu;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblGhichu;
    private javax.swing.JLabel lblGioitinh;
    private javax.swing.JLabel lblHoten;
    private javax.swing.JLabel lblKhautruBH;
    private javax.swing.JLabel lblLuongcoban;
    private javax.swing.JLabel lblMaNV;
    private javax.swing.JLabel lblNgaysinh;
    private javax.swing.JLabel lblPhongban;
    private javax.swing.JLabel lblSDT;
    private javax.swing.JLabel lblTaikhoanhientai;
    private javax.swing.JLabel lblThangnam;
    private javax.swing.JLabel lblThuclinh;
    private javax.swing.JLabel lblTienphat;
    private javax.swing.JLabel lblTienthuong;
    private javax.swing.JLabel lblTieudechinh;
    private javax.swing.JLabel lblTrangthai;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlThongtincanhan;
    private javax.swing.JPanel pnlThongtinluong;
    private javax.swing.JTextField txtChucvu;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtGhichu;
    private javax.swing.JTextField txtGioitinh;
    private javax.swing.JTextField txtHoten;
    private javax.swing.JTextField txtKhautruBH;
    private javax.swing.JTextField txtLuongcoban;
    private javax.swing.JTextField txtMaNV;
    private javax.swing.JTextField txtNgaysinh;
    private javax.swing.JTextField txtPhongban;
    private javax.swing.JTextField txtSDT;
    private javax.swing.JTextField txtThangnam;
    private javax.swing.JTextField txtThuclinh;
    private javax.swing.JTextField txtTienphat;
    private javax.swing.JTextField txtTienthuong;
    private javax.swing.JTextField txtTrangthai;
    // End of variables declaration//GEN-END:variables
}
