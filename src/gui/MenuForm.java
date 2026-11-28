package gui;
import gui.UserSession;

public class MenuForm extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MenuForm.class.getName());
    
    public MenuForm() {
        initComponents();
        setLocationRelativeTo(null);
        apDungPhanQuyen();
    }
    
    private void apDungPhanQuyen() {
        String user = UserSession.getTenDangNhap() != null ? UserSession.getTenDangNhap() : "Khách";
        String quyen = UserSession.getQuyenHan() != null ? UserSession.getQuyenHan() : "Nhân viên";
        String maNV = UserSession.getMaNV() != null ? UserSession.getMaNV() : "Không gắn MaNV";

        boolean isAdmin = UserSession.isAdmin();

        // Admin mở đủ 6 chức năng; tài khoản thường hạn chế lương, hợp đồng, danh mục
        btnNhansu.setEnabled(true);
        btnCongvaphep.setEnabled(true);
        btnPhucloi.setEnabled(true);

        btnBangluong.setEnabled(isAdmin);
        btnHopdong.setEnabled(isAdmin);
        btnDanhmuc.setEnabled(isAdmin);

        if (isAdmin) {
            lblStatus.setText("Tài khoản: " + user + " | Quyền: " + quyen + " | Toàn quyền truy cập");
        } else {
            lblStatus.setText("Tài khoản: " + user + " (" + maNV + ") | Quyền: " + quyen + " | Hạn chế: Bảng lương, Hợp đồng, Danh mục");
        }
    }
    
    private <T extends javax.swing.JFrame> void moCuaSoRieng(String tenForm, java.util.function.Supplier<T> factory) {
        try {
            T frame = factory.get();
            frame.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            lblStatus.setText("Đã mở cửa sổ: " + tenForm);
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, "Không thể mở " + tenForm, ex);
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Không thể mở " + tenForm + ": " + ex.getMessage(),
                    "Lỗi mở form",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTieude = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        btnDangxuat = new javax.swing.JButton();
        lblNhomchucnang = new javax.swing.JLabel();
        btnNhansu = new javax.swing.JButton();
        btnBangluong = new javax.swing.JButton();
        btnCongvaphep = new javax.swing.JButton();
        btnHopdong = new javax.swing.JButton();
        btnDanhmuc = new javax.swing.JButton();
        btnPhucloi = new javax.swing.JButton();
        btnThoatapp = new javax.swing.JButton();
        pnlFooter = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Menu Chính - Hệ Thống Quản Lý Nhân Sự");
        setPreferredSize(new java.awt.Dimension(900, 560));
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlHeader.setBackground(new java.awt.Color(0, 0, 51));
        pnlHeader.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTieude.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTieude.setForeground(new java.awt.Color(255, 255, 255));
        lblTieude.setText("HỆ THỐNG QUẢN LÝ NHÂN SỰ");
        pnlHeader.add(lblTieude, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 14, 560, 32));

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(203, 213, 225));
        lblSubtitle.setText("Quản lý các phân hệ độc lập");
        pnlHeader.add(lblSubtitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 46, 560, 22));

        btnDangxuat.setBackground(new java.awt.Color(220, 38, 38));
        btnDangxuat.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnDangxuat.setForeground(new java.awt.Color(255, 255, 255));
        btnDangxuat.setText("Đăng xuất");
        btnDangxuat.addActionListener(this::btnDangxuatActionPerformed);
        pnlHeader.add(btnDangxuat, new org.netbeans.lib.awtextra.AbsoluteConstraints(742, 22, 128, 40));

        getContentPane().add(pnlHeader, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 900, 84));

        lblNhomchucnang.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblNhomchucnang.setForeground(new java.awt.Color(15, 23, 42));
        lblNhomchucnang.setText("CHỌN PHÂN HỆ NGHIỆP VỤ");
        getContentPane().add(lblNhomchucnang, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 102, 400, 24));

        btnNhansu.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnNhansu.setText("Quản lý nhân sự");
        btnNhansu.addActionListener(this::btnNhansuActionPerformed);
        getContentPane().add(btnNhansu, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 140, 268, 116));

        btnBangluong.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnBangluong.setText("Bảng lương");
        btnBangluong.addActionListener(this::btnBangluongActionPerformed);
        getContentPane().add(btnBangluong, new org.netbeans.lib.awtextra.AbsoluteConstraints(316, 140, 268, 116));

        btnCongvaphep.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnCongvaphep.setText("Công và phép");
        btnCongvaphep.addActionListener(this::btnCongvaphepActionPerformed);
        getContentPane().add(btnCongvaphep, new org.netbeans.lib.awtextra.AbsoluteConstraints(604, 140, 268, 114));

        btnHopdong.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnHopdong.setText("Hợp đồng lao động");
        btnHopdong.addActionListener(this::btnHopdongActionPerformed);
        getContentPane().add(btnHopdong, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 280, 268, 116));

        btnDanhmuc.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnDanhmuc.setText("Danh mục");
        btnDanhmuc.addActionListener(this::btnDanhmucActionPerformed);
        getContentPane().add(btnDanhmuc, new org.netbeans.lib.awtextra.AbsoluteConstraints(316, 280, 268, 116));

        btnPhucloi.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnPhucloi.setText("Chế độ phúc lợi");
        btnPhucloi.addActionListener(this::btnPhucloiActionPerformed);
        getContentPane().add(btnPhucloi, new org.netbeans.lib.awtextra.AbsoluteConstraints(604, 280, 268, 116));

        btnThoatapp.setBackground(new java.awt.Color(71, 85, 105));
        btnThoatapp.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnThoatapp.setForeground(new java.awt.Color(255, 255, 255));
        btnThoatapp.setText("Thoát");
        btnThoatapp.addActionListener(this::btnThoatappActionPerformed);
        getContentPane().add(btnThoatapp, new org.netbeans.lib.awtextra.AbsoluteConstraints(752, 422, 120, 38));

        pnlFooter.setBackground(new java.awt.Color(226, 232, 240));
        pnlFooter.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblStatus.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(51, 65, 85));
        lblStatus.setText("Sẵn sàng - Nhấn vào từng nút để mở cửa sổ riêng");
        pnlFooter.add(lblStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 8, 840, 22));

        getContentPane().add(pnlFooter, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 484, 900, 38));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnNhansuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNhansuActionPerformed
        moCuaSoRieng("Quản lý Nhân sự", NhanSuForm::new);
    }//GEN-LAST:event_btnNhansuActionPerformed

    private void btnBangluongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBangluongActionPerformed
        moCuaSoRieng("Bảng lương", BangLuongForm::new);
    }//GEN-LAST:event_btnBangluongActionPerformed

    private void btnCongvaphepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCongvaphepActionPerformed
        moCuaSoRieng("Công và phép", CongVaPhepForm::new);
    }//GEN-LAST:event_btnCongvaphepActionPerformed

    private void btnHopdongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHopdongActionPerformed
        moCuaSoRieng("Hợp đồng lao động", HopDongLaoDongForm::new);
    }//GEN-LAST:event_btnHopdongActionPerformed

    private void btnDanhmucActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDanhmucActionPerformed
        moCuaSoRieng("Danh mục", DanhMucForm::new);
    }//GEN-LAST:event_btnDanhmucActionPerformed

    private void btnPhucloiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPhucloiActionPerformed
        moCuaSoRieng("Chế độ phúc lợi", CheDoPhucLoiForm::new);
    }//GEN-LAST:event_btnPhucloiActionPerformed

    private void btnDangxuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDangxuatActionPerformed
        int chon = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn đăng xuất?",
                "Xác nhận",
                javax.swing.JOptionPane.YES_NO_OPTION
        );
        if (chon == javax.swing.JOptionPane.YES_OPTION) {
            UserSession.clear();
            LoginForm login = new LoginForm();
            login.setLocationRelativeTo(null);
            login.setVisible(true);
            this.dispose();
        }
    }//GEN-LAST:event_btnDangxuatActionPerformed

    private void btnThoatappActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThoatappActionPerformed
        int chon = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn thoát chương trình?",
                "Xác nhận",
                javax.swing.JOptionPane.YES_NO_OPTION
        );
        if (chon == javax.swing.JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }//GEN-LAST:event_btnThoatappActionPerformed

    
    public static void main(String args[]) {        
        java.awt.EventQueue.invokeLater(() -> new MenuForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBangluong;
    private javax.swing.JButton btnCongvaphep;
    private javax.swing.JButton btnDangxuat;
    private javax.swing.JButton btnDanhmuc;
    private javax.swing.JButton btnHopdong;
    private javax.swing.JButton btnNhansu;
    private javax.swing.JButton btnPhucloi;
    private javax.swing.JButton btnThoatapp;
    private javax.swing.JLabel lblNhomchucnang;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTieude;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    // End of variables declaration//GEN-END:variables
}
