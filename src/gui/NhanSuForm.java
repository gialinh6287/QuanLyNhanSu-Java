package gui;
import utils.DBConnection;
public class NhanSuForm extends javax.swing.JFrame {
    private javax.swing.JTable table;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(NhanSuForm.class.getName());
    private javax.swing.Timer searchTimer;
    private javax.swing.SwingWorker<javax.swing.table.DefaultTableModel, Void> searchWorker;

    
    public NhanSuForm() {
        System.setProperty("sun.java2d.uiScale", "1.0");
        initComponents();
        loadDataToTable("SELECT * FROM NhanVien");
        loadComboPhongBan();
        initLiveSearch();
        loadDataToTable("SELECT * FROM NhanVien");
        txtTimkiem.putClientProperty(
        com.formdev.flatlaf.FlatClientProperties.PLACEHOLDER_TEXT, 
        "Họ và tên, mã nhân sự hoặc mã phòng ban"
        );    
    }
    


    private void initLiveSearch() {
        
        searchTimer = new javax.swing.Timer(250, e -> locNhanVienBatDongBo());
        searchTimer.setRepeats(false);

        javax.swing.event.DocumentListener docListener = new javax.swing.event.DocumentListener() {
            private void triggerSearch() {
                searchTimer.restart();
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                triggerSearch();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                triggerSearch();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                triggerSearch();
            }
        };

        txtTimkiem.getDocument().addDocumentListener(docListener);
        cboPhongban.addActionListener(e -> searchTimer.restart());

    }
    
    private void locNhanVienBatDongBo() {
        final String tuKhoa = txtTimkiem.getText().trim();
        final Object selectedPB = cboPhongban.getSelectedItem();
        final String phongBan = selectedPB == null ? "Tất cả" : selectedPB.toString().trim();
        final String keywordPattern = "%" + tuKhoa + "%";

        if (searchWorker != null && !searchWorker.isDone()) {
            searchWorker.cancel(true);
        }

        searchWorker = new javax.swing.SwingWorker<javax.swing.table.DefaultTableModel, Void>() {
            @Override
            protected javax.swing.table.DefaultTableModel doInBackground() throws Exception {
                String[] columns = {"Mã NV", "Họ và tên", "Ngày sinh", "Giới tính", "SĐT", "Email", "CCCD", "Mã PB", "Mã CV", "Trạng thái"};
                javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(columns, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

                String sql;
                boolean locTheoPB = !"Tất cả".equalsIgnoreCase(phongBan);
                if (!locTheoPB) {
                    sql = "SELECT MaNV, HoTen, NgaySinh, GioiTinh, SDT, Email, CCCD, MaPB, MaCV, TrangThai FROM NhanVien WHERE MaNV LIKE ? OR HoTen LIKE ? OR SDT LIKE ? OR MaPB LIKE ?";
                } else {
                    sql = "SELECT MaNV, HoTen, NgaySinh, GioiTinh, SDT, Email, CCCD, MaPB, MaCV, TrangThai FROM NhanVien WHERE (MaNV LIKE ? OR HoTen LIKE ? OR SDT LIKE ?) AND MaPB = ?";
                }

                try (java.sql.Connection conn = DBConnection.getConnection();
                     java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, keywordPattern);
                    pstmt.setString(2, keywordPattern);
                    pstmt.setString(3, keywordPattern);
                    if (!locTheoPB) {
                        pstmt.setString(4, keywordPattern);
                    } else {
                        pstmt.setString(4, phongBan);
                    }

                    try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                        while (rs.next()) {
                            if (isCancelled()) {
                                return null;
                            }
                            model.addRow(new Object[]{
                                rs.getString("MaNV"),
                                rs.getString("HoTen"),
                                rs.getObject("NgaySinh"),
                                rs.getString("GioiTinh"),
                                rs.getString("SDT"),
                                rs.getString("Email"),
                                rs.getString("CCCD"),
                                rs.getString("MaPB"),
                                rs.getString("MaCV"),
                                rs.getString("TrangThai")
                            });
                        }
                    }
                }
                return model;
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return;
                }
                try {
                    javax.swing.table.DefaultTableModel resultModel = get();
                    if (resultModel != null) {
                        tblNhanvien.setModel(resultModel);
                    }
                } catch (Exception ex) {
                    System.err.println("Lỗi lọc nhân viên: " + ex.getMessage());
                }
            }
        };

        searchWorker.execute();
    }
    
    private void loadComboPhongBan() {
        cboPhongban.removeAllItems();
        cboPhongban.addItem("Tất cả");

        String sql = "SELECT DISTINCT MaPB FROM NhanVien WHERE MaPB IS NOT NULL AND LTRIM(RTRIM(MaPB)) <> '' ORDER BY MaPB";
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                cboPhongban.addItem(rs.getString("MaPB").trim());
            }
        } catch (Exception e) {
            System.err.println("Không tải được danh sách phòng ban: " + e.getMessage());
        }
    }

    private String valueOrEmpty(Object val) {
        return val == null ? "" : val.toString();
    }


    private void loadDataToTable(String sql, Object... params) {
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel();
        
        // Đặt tiêu đề cho các cột của bảng
        model.setColumnIdentifiers(new Object[]{
            "Mã NV", "Họ và tên", "Ngày sinh", "Giới tính", "SĐT", "Email", "CCCD", "Mã PB", "Mã CV", "Trạng thái"
        });

        try {
            java.sql.Connection conn = utils.DBConnection.getConnection();
            java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);

            // Truyền tham số tìm kiếm (nếu có)
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }

            java.sql.ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("MaNV"),
                    rs.getString("HoTen"),
                    rs.getString("NgaySinh"),
                    rs.getString("GioiTinh"),
                    rs.getString("SDT"),
                    rs.getString("Email"),
                    rs.getString("CCCD"),
                    rs.getString("MaPB"),
                    rs.getString("MaCV"),
                    rs.getString("TrangThai")
                });
            }

            tblNhanvien.setModel(model);
            rs.close();
            pstmt.close();
            conn.close();
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu bảng: " + e.getMessage());
            e.printStackTrace();
        }
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTieude = new javax.swing.JLabel();
        pnlThongtinnhansu = new javax.swing.JPanel();
        lblSDT = new javax.swing.JLabel();
        lblMaNV = new javax.swing.JLabel();
        lblHoten = new javax.swing.JLabel();
        lblNgaysinh = new javax.swing.JLabel();
        lblGioitinh = new javax.swing.JLabel();
        txtSDT = new javax.swing.JTextField();
        txtMaNV = new javax.swing.JTextField();
        txtHoten = new javax.swing.JTextField();
        txtNgaysinh = new javax.swing.JTextField();
        txtGioitinh = new javax.swing.JTextField();
        lblTrangthai = new javax.swing.JLabel();
        lblEmail = new javax.swing.JLabel();
        lblCCCD = new javax.swing.JLabel();
        lblMaPB = new javax.swing.JLabel();
        lblMaCV = new javax.swing.JLabel();
        txtTrangthai = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        txtCCCD = new javax.swing.JTextField();
        txtMaPB = new javax.swing.JTextField();
        txtMaCV = new javax.swing.JTextField();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        pnlTimkiemnhansu = new javax.swing.JPanel();
        lblTukhoa = new javax.swing.JLabel();
        txtTimkiem = new javax.swing.JTextField();
        lblPhongban = new javax.swing.JLabel();
        cboPhongban = new javax.swing.JComboBox<>();
        btnTimkiem = new javax.swing.JButton();
        btnHientatca = new javax.swing.JButton();
        pnlDanhsachnhansu = new javax.swing.JPanel();
        spNhanvien = new javax.swing.JScrollPane();
        tblNhanvien = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setSize(new java.awt.Dimension(1000, 880));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTieude.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTieude.setForeground(new java.awt.Color(0, 0, 102));
        lblTieude.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTieude.setText("QUẢN LÝ THÔNG TIN NHÂN SỰ");
        getContentPane().add(lblTieude, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 0, 960, 40));

        pnlThongtinnhansu.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin nhân sự", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlThongtinnhansu.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblSDT.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblSDT.setText("Số điện thoại:");
        pnlThongtinnhansu.add(lblSDT, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 242, 105, 25));

        lblMaNV.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblMaNV.setText("Mã nhân viên:");
        pnlThongtinnhansu.add(lblMaNV, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 42, 105, 25));

        lblHoten.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHoten.setText("Họ và tên:");
        pnlThongtinnhansu.add(lblHoten, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 92, 105, 25));

        lblNgaysinh.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblNgaysinh.setText("Ngày sinh:");
        pnlThongtinnhansu.add(lblNgaysinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 142, 105, 25));

        lblGioitinh.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblGioitinh.setText("Giới tính:");
        pnlThongtinnhansu.add(lblGioitinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 192, 105, 25));

        txtSDT.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinnhansu.add(txtSDT, new org.netbeans.lib.awtextra.AbsoluteConstraints(142, 239, 255, 30));

        txtMaNV.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinnhansu.add(txtMaNV, new org.netbeans.lib.awtextra.AbsoluteConstraints(142, 39, 255, 30));

        txtHoten.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinnhansu.add(txtHoten, new org.netbeans.lib.awtextra.AbsoluteConstraints(142, 89, 255, 30));

        txtNgaysinh.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinnhansu.add(txtNgaysinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(142, 139, 255, 30));

        txtGioitinh.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinnhansu.add(txtGioitinh, new org.netbeans.lib.awtextra.AbsoluteConstraints(142, 189, 255, 30));

        lblTrangthai.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTrangthai.setText("Trạng thái:");
        pnlThongtinnhansu.add(lblTrangthai, new org.netbeans.lib.awtextra.AbsoluteConstraints(502, 242, 115, 25));

        lblEmail.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblEmail.setText("Email:");
        pnlThongtinnhansu.add(lblEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(502, 42, 115, 25));

        lblCCCD.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblCCCD.setText("CCCD:");
        pnlThongtinnhansu.add(lblCCCD, new org.netbeans.lib.awtextra.AbsoluteConstraints(502, 92, 115, 25));

        lblMaPB.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblMaPB.setText("Mã phòng ban:");
        pnlThongtinnhansu.add(lblMaPB, new org.netbeans.lib.awtextra.AbsoluteConstraints(502, 142, 115, 25));

        lblMaCV.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblMaCV.setText("Mã chức vụ:");
        pnlThongtinnhansu.add(lblMaCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(502, 192, 115, 25));

        txtTrangthai.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinnhansu.add(txtTrangthai, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 239, 267, 30));

        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinnhansu.add(txtEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 39, 267, 30));

        txtCCCD.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinnhansu.add(txtCCCD, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 89, 267, 30));

        txtMaPB.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinnhansu.add(txtMaPB, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 139, 267, 30));

        txtMaCV.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinnhansu.add(txtMaCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 189, 267, 30));

        getContentPane().add(pnlThongtinnhansu, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 60, 960, 320));

        btnAdd.setBackground(new java.awt.Color(0, 0, 51));
        btnAdd.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/plus-removebg-preview.png"))); // NOI18N
        btnAdd.setText("Thêm");
        btnAdd.addActionListener(this::btnAddActionPerformed);
        getContentPane().add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 410, 105, 34));

        btnUpdate.setBackground(new java.awt.Color(0, 0, 51));
        btnUpdate.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdate.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/edit-removebg-preview.png"))); // NOI18N
        btnUpdate.setText("Cập nhật");
        btnUpdate.addActionListener(this::btnUpdateActionPerformed);
        getContentPane().add(btnUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 410, 125, 34));

        btnDelete.setBackground(new java.awt.Color(0, 0, 51));
        btnDelete.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnDelete.setForeground(new java.awt.Color(255, 255, 255));
        btnDelete.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/trash-removebg-preview.png"))); // NOI18N
        btnDelete.setText("Xóa");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);
        getContentPane().add(btnDelete, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 410, 125, 34));

        btnRefresh.setBackground(new java.awt.Color(0, 0, 51));
        btnRefresh.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnRefresh.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/refresh-removebg-preview.png"))); // NOI18N
        btnRefresh.setText("Làm mới");
        btnRefresh.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnRefreshMouseClicked(evt);
            }
        });
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);
        getContentPane().add(btnRefresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 410, 125, 34));

        pnlTimkiemnhansu.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Tìm kiếm nhân sự", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlTimkiemnhansu.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTukhoa.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTukhoa.setText("Từ khóa:");
        pnlTimkiemnhansu.add(lblTukhoa, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 52, 70, 25));

        txtTimkiem.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlTimkiemnhansu.add(txtTimkiem, new org.netbeans.lib.awtextra.AbsoluteConstraints(92, 49, 346, 30));

        lblPhongban.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblPhongban.setText("Phòng ban:");
        pnlTimkiemnhansu.add(lblPhongban, new org.netbeans.lib.awtextra.AbsoluteConstraints(465, 52, 90, 25));

        cboPhongban.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        cboPhongban.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả" }));
        pnlTimkiemnhansu.add(cboPhongban, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 49, 120, 30));

        btnTimkiem.setBackground(new java.awt.Color(0, 0, 51));
        btnTimkiem.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnTimkiem.setForeground(new java.awt.Color(255, 255, 255));
        btnTimkiem.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/search-removebg-preview.png"))); // NOI18N
        btnTimkiem.setText("Tìm kiếm");
        btnTimkiem.addActionListener(this::btnTimkiemActionPerformed);
        pnlTimkiemnhansu.add(btnTimkiem, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 46, 125, 35));

        btnHientatca.setBackground(new java.awt.Color(102, 102, 102));
        btnHientatca.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnHientatca.setForeground(new java.awt.Color(255, 255, 255));
        btnHientatca.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/list-removebg-preview.png"))); // NOI18N
        btnHientatca.setText("Tất cả");
        btnHientatca.addActionListener(this::btnHientatcaActionPerformed);
        pnlTimkiemnhansu.add(btnHientatca, new org.netbeans.lib.awtextra.AbsoluteConstraints(833, 46, 118, 35));

        getContentPane().add(pnlTimkiemnhansu, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 450, 960, 115));

        pnlDanhsachnhansu.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Danh sách nhân sự", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlDanhsachnhansu.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblNhanvien.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblNhanvien.setModel(new javax.swing.table.DefaultTableModel(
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
        tblNhanvien.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblNhanvienMouseClicked(evt);
            }
        });
        spNhanvien.setViewportView(tblNhanvien);

        pnlDanhsachnhansu.add(spNhanvien, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 36, 940, 228));

        getContentPane().add(pnlDanhsachnhansu, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 580, 960, 275));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tblNhanvienMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblNhanvienMouseClicked
        int row = tblNhanvien.getSelectedRow();
        if (row >= 0) {
            txtMaNV.setText(valueOrEmpty(tblNhanvien.getValueAt(row, 0)));
            txtHoten.setText(valueOrEmpty(tblNhanvien.getValueAt(row, 1)));
            txtNgaysinh.setText(valueOrEmpty(tblNhanvien.getValueAt(row, 2)));
            txtGioitinh.setText(valueOrEmpty(tblNhanvien.getValueAt(row, 3)));
            txtSDT.setText(valueOrEmpty(tblNhanvien.getValueAt(row, 4)));
            txtEmail.setText(valueOrEmpty(tblNhanvien.getValueAt(row, 5)));
            txtCCCD.setText(valueOrEmpty(tblNhanvien.getValueAt(row, 6)));
            txtMaPB.setText(valueOrEmpty(tblNhanvien.getValueAt(row, 7)));
            txtMaCV.setText(valueOrEmpty(tblNhanvien.getValueAt(row, 8)));
            txtTrangthai.setText(valueOrEmpty(tblNhanvien.getValueAt(row, 9)));
        }
    }//GEN-LAST:event_tblNhanvienMouseClicked

    private void btnRefreshMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnRefreshMouseClicked
        txtMaNV.setText("");
        txtHoten.setText("");
        txtNgaysinh.setText("");
        txtGioitinh.setText("");
        txtSDT.setText("");
        txtEmail.setText("");
        txtCCCD.setText("");
        txtMaPB.setText("");
        txtMaCV.setText("");
        txtTrangthai.setText("");
        txtMaNV.requestFocus();
    }//GEN-LAST:event_btnRefreshMouseClicked

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
                String maNV = txtMaNV.getText().trim();
        String hoTen = txtHoten.getText().trim();
        String ngaySinh = txtNgaysinh.getText().trim();
        String gioiTinh = txtGioitinh.getText().trim();
        String sdt = txtSDT.getText().trim();
        String email = txtEmail.getText().trim();
        String cccd = txtCCCD.getText().trim();
        String maPB = txtMaPB.getText().trim();
        String maCV = txtMaCV.getText().trim();
        String trangThai = txtTrangthai.getText().trim();

        if (maNV.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã nhân viên!");
            txtMaNV.requestFocus();
            return;
        }
        if (hoTen.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập Họ và tên!");
            txtHoten.requestFocus();
            return;
        }
        if (ngaySinh.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập Ngày sinh!");
            txtNgaysinh.requestFocus();
            return;
        }
        if (gioiTinh.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập Giới tính!");
            txtGioitinh.requestFocus();
            return;
        }
        if (sdt.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập Số điện thoại!");
            txtSDT.requestFocus();
            return;
        }
        if (cccd.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập CCCD!");
            txtCCCD.requestFocus();
            return;
        }
        if (maPB.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã phòng ban!");
            txtMaPB.requestFocus();
            return;
        }
        if (maCV.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã chức vụ!");
            txtMaCV.requestFocus();
            return;
        }

        try {
            java.time.LocalDate.parse(ngaySinh, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (java.time.format.DateTimeParseException ex) {
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Ngày sinh không hợp lệ! Vui lòng nhập theo định dạng yyyy-MM-dd (ví dụ: 2007-06-16)."
            );
            txtNgaysinh.requestFocus();
            return;
        }

        if (!sdt.matches("0\\d{9}")) {
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Số điện thoại không hợp lệ! Vui lòng nhập đúng 10 chữ số (ví dụ: 0987654321)."
            );
            txtSDT.requestFocus();
            return;
        }

        if (!cccd.matches("\\d{12}")) {
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "CCCD không hợp lệ! Vui lòng nhập đúng 12 chữ số (ví dụ: 012345678901)."
            );
            txtCCCD.requestFocus();
            return;
        }

        String sql = "INSERT INTO NhanVien (MaNV, HoTen, NgaySinh, GioiTinh, SDT, Email, CCCD, MaPB, MaCV, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, maNV);
            pstmt.setString(2, hoTen);
            pstmt.setString(3, ngaySinh);
            pstmt.setString(4, gioiTinh);
            pstmt.setString(5, sdt);
            pstmt.setString(6, email);
            pstmt.setString(7, cccd);
            pstmt.setString(8, maPB);
            pstmt.setString(9, maCV);
            pstmt.setString(10, trangThai);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                javax.swing.JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công!");
                btnRefreshActionPerformed(evt);
                loadDataToTable("SELECT * FROM NhanVien");
                loadComboPhongBan();
            }
        } catch (Exception e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.contains("PRIMARY KEY") || msg.contains("UNIQUE KEY") || msg.contains("duplicate key")) {
                javax.swing.JOptionPane.showMessageDialog(this, "Mã nhân viên đã tồn tại! Vui lòng nhập mã khác.");
                txtMaNV.requestFocus();
            } else if (msg.contains("FOREIGN KEY")) {
                javax.swing.JOptionPane.showMessageDialog(this, "Mã phòng ban hoặc mã chức vụ không tồn tại trong hệ thống!");
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Lỗi thêm dữ liệu: " + msg);
            }
            e.printStackTrace();
        }
    
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
                String maNV = txtMaNV.getText().trim();
        String hoTen = txtHoten.getText().trim();
        String ngaySinh = txtNgaysinh.getText().trim();
        String gioiTinh = txtGioitinh.getText().trim();
        String sdt = txtSDT.getText().trim();
        String email = txtEmail.getText().trim();
        String cccd = txtCCCD.getText().trim();
        String maPB = txtMaPB.getText().trim();
        String maCV = txtMaCV.getText().trim();
        String trangThai = txtTrangthai.getText().trim();

        if (maNV.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập hoặc chọn Mã nhân viên cần cập nhật!");
            txtMaNV.requestFocus();
            return;
        }
        if (hoTen.isEmpty() || ngaySinh.isEmpty() || gioiTinh.isEmpty()
                || sdt.isEmpty() || cccd.isEmpty() || maPB.isEmpty() || maCV.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ các trường thông tin bắt buộc!");
            return;
        }

        try {
            java.time.LocalDate.parse(ngaySinh, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (java.time.format.DateTimeParseException ex) {
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Ngày sinh không hợp lệ! Vui lòng nhập theo định dạng yyyy-MM-dd (ví dụ: 2007-06-16)."
            );
            txtNgaysinh.requestFocus();
            return;
        }

        if (!sdt.matches("0\\d{9}")) {
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Số điện thoại không hợp lệ! Vui lòng nhập đúng 10 chữ số (ví dụ: 0987654321)."
            );
            txtSDT.requestFocus();
            return;
        }

        if (!cccd.matches("\\d{12}")) {
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "CCCD không hợp lệ! Vui lòng nhập đúng 12 chữ số (ví dụ: 012345678901)."
            );
            txtCCCD.requestFocus();
            return;
        }

        String sql = "UPDATE NhanVien SET HoTen=?, NgaySinh=?, GioiTinh=?, SDT=?, Email=?, CCCD=?, MaPB=?, MaCV=?, TrangThai=? WHERE MaNV=?";
        try (java.sql.Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, hoTen);
            pstmt.setString(2, ngaySinh);
            pstmt.setString(3, gioiTinh);
            pstmt.setString(4, sdt);
            pstmt.setString(5, email);
            pstmt.setString(6, cccd);
            pstmt.setString(7, maPB);
            pstmt.setString(8, maCV);
            pstmt.setString(9, trangThai);
            pstmt.setString(10, maNV);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                javax.swing.JOptionPane.showMessageDialog(this, "Cập nhật thông tin thành công!");
                loadDataToTable("SELECT * FROM NhanVien");
                loadComboPhongBan();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Không tìm thấy Mã nhân viên để cập nhật!");
            }
        } catch (Exception e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.contains("FOREIGN KEY")) {
                javax.swing.JOptionPane.showMessageDialog(this, "Mã phòng ban hoặc mã chức vụ không tồn tại trong hệ thống!");
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Lỗi cập nhật: " + msg);
            }
            e.printStackTrace();
        }
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
                String maNV = txtMaNV.getText().trim();

        if (maNV.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập hoặc chọn Mã nhân viên cần xóa!");
            txtMaNV.requestFocus();
            return;
        }

        int confirm = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa nhân viên có mã: " + maNV + " không?",
            "Xác nhận xóa",
            javax.swing.JOptionPane.YES_NO_OPTION
        );

        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM NhanVien WHERE MaNV=?";
            try (java.sql.Connection conn = DBConnection.getConnection();
                 java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, maNV);
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Đã xóa nhân viên thành công!");
                    btnRefreshActionPerformed(evt);
                    loadDataToTable("SELECT * FROM NhanVien");
                    loadComboPhongBan();
                } else {
                    javax.swing.JOptionPane.showMessageDialog(this, "Không tìm thấy Mã nhân viên cần xóa trong CSDL!");
                }
            } catch (Exception e) {
                String msg = e.getMessage() == null ? "" : e.getMessage();
                if (msg.contains("FOREIGN KEY")) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Không thể xóa vì nhân viên đang có dữ liệu liên quan ở bảng khác!");
                } else {
                    javax.swing.JOptionPane.showMessageDialog(this, "Lỗi xóa dữ liệu: " + msg);
                }
                e.printStackTrace();
            }
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        txtMaNV.setText("");
        txtHoten.setText("");
        txtNgaysinh.setText("");
        txtGioitinh.setText("");
        txtSDT.setText("");
        txtEmail.setText("");
        txtCCCD.setText("");
        txtMaPB.setText("");
        txtMaCV.setText("");
        txtTrangthai.setText("");
        txtMaNV.requestFocus();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnTimkiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimkiemActionPerformed
        locNhanVien();
    }//GEN-LAST:event_btnTimkiemActionPerformed
    
    private void locNhanVien() {
        String tuKhoa = txtTimkiem.getText().trim();
        Object selectedPB = cboPhongban.getSelectedItem();
        String phongBan = selectedPB == null ? "Tất cả" : selectedPB.toString();
        String keywordPattern = "%" + tuKhoa + "%";

        if ("Tất cả".equals(phongBan)) {
            String sql = "SELECT * FROM NhanVien WHERE MaNV LIKE ? OR HoTen LIKE ? OR SDT LIKE ?";
            loadDataToTable(sql, keywordPattern, keywordPattern, keywordPattern);
        } else {
            String sql = "SELECT * FROM NhanVien WHERE (MaNV LIKE ? OR HoTen LIKE ? OR SDT LIKE ?) AND MaPB = ?";
            loadDataToTable(sql, keywordPattern, keywordPattern, keywordPattern, phongBan);
        }
    }
    
    private void btnHientatcaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHientatcaActionPerformed
        txtTimkiem.setText("");
        if (cboPhongban.getItemCount() > 0) {
            cboPhongban.setSelectedIndex(0);
        }
        loadDataToTable("SELECT * FROM NhanVien");
    }//GEN-LAST:event_btnHientatcaActionPerformed
    

    public static void main(String args[]) {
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
        
        try {
        com.formdev.flatlaf.FlatLightLaf.setup();
    } catch (Exception ex) {
        System.err.println("Failed to initialize LaF");
    }

    java.awt.EventQueue.invokeLater(new Runnable() {
        public void run() {
            new NhanSuForm().setVisible(true);
        }
    });
        
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnHientatca;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnTimkiem;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cboPhongban;
    private javax.swing.JLabel lblCCCD;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblGioitinh;
    private javax.swing.JLabel lblHoten;
    private javax.swing.JLabel lblMaCV;
    private javax.swing.JLabel lblMaNV;
    private javax.swing.JLabel lblMaPB;
    private javax.swing.JLabel lblNgaysinh;
    private javax.swing.JLabel lblPhongban;
    private javax.swing.JLabel lblSDT;
    private javax.swing.JLabel lblTieude;
    private javax.swing.JLabel lblTrangthai;
    private javax.swing.JLabel lblTukhoa;
    private javax.swing.JPanel pnlDanhsachnhansu;
    private javax.swing.JPanel pnlThongtinnhansu;
    private javax.swing.JPanel pnlTimkiemnhansu;
    private javax.swing.JScrollPane spNhanvien;
    private javax.swing.JTable tblNhanvien;
    private javax.swing.JTextField txtCCCD;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtGioitinh;
    private javax.swing.JTextField txtHoten;
    private javax.swing.JTextField txtMaCV;
    private javax.swing.JTextField txtMaNV;
    private javax.swing.JTextField txtMaPB;
    private javax.swing.JTextField txtNgaysinh;
    private javax.swing.JTextField txtSDT;
    private javax.swing.JTextField txtTimkiem;
    private javax.swing.JTextField txtTrangthai;
    // End of variables declaration//GEN-END:variables
}
