package gui;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class DanhMucForm extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DanhMucForm.class.getName());

    public DanhMucForm() {
        initComponents();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        loadCaLamViecToTable();
        styleTableCaLamViec();
        loadPhongBanToTable();
        styleTablePhongBan();
        loadChucVuToTable();
        styleTableChucVu();
        initSearchChucVu();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        pnlThongtinPB = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        txtMaPB = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtTenPB = new javax.swing.JTextField();
        btnThemPB = new javax.swing.JButton();
        btnSuaPB = new javax.swing.JButton();
        btnXoaPB = new javax.swing.JButton();
        btnLammoiPB = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        txtMota = new javax.swing.JTextField();
        pnlDanhsachPB = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblPhongban = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        pnlDanhsachCV = new javax.swing.JPanel();
        lblTimkiemCV = new javax.swing.JLabel();
        txtTimkiemCV = new javax.swing.JTextField();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblChucvu = new javax.swing.JTable();
        lblTongCV = new javax.swing.JLabel();
        pnlThongtinCV = new javax.swing.JPanel();
        lblPhucapCV = new javax.swing.JLabel();
        txtPhucapCV = new javax.swing.JTextField();
        lblMaCV = new javax.swing.JLabel();
        txtMaCV = new javax.swing.JTextField();
        lblTenCV = new javax.swing.JLabel();
        txtTenCV = new javax.swing.JTextField();
        btnLammoiCV = new javax.swing.JButton();
        btnThemCV = new javax.swing.JButton();
        btnSuaCV = new javax.swing.JButton();
        btnXoaCV = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        pnlThongtinca = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtMaca = new javax.swing.JTextField();
        txtTenca = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtGiora = new javax.swing.JTextField();
        txtGiovao = new javax.swing.JTextField();
        pnlDanhsachca = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCalamviec = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jTabbedPane1.setPreferredSize(new java.awt.Dimension(967, 810));

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlThongtinPB.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin phòng ban", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel5.setText("Mã phòng");

        txtMaPB.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel6.setText("Tên phòng");

        txtTenPB.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N

        btnThemPB.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnThemPB.setText("Thêm");
        btnThemPB.addActionListener(this::btnThemPBActionPerformed);

        btnSuaPB.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnSuaPB.setText("Sửa");
        btnSuaPB.addActionListener(this::btnSuaPBActionPerformed);

        btnXoaPB.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnXoaPB.setText("Xóa");
        btnXoaPB.addActionListener(this::btnXoaPBActionPerformed);

        btnLammoiPB.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnLammoiPB.setText("Làm mới");
        btnLammoiPB.addActionListener(this::btnLammoiPBActionPerformed);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel7.setText("Mô tả");

        txtMota.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N

        javax.swing.GroupLayout pnlThongtinPBLayout = new javax.swing.GroupLayout(pnlThongtinPB);
        pnlThongtinPB.setLayout(pnlThongtinPBLayout);
        pnlThongtinPBLayout.setHorizontalGroup(
            pnlThongtinPBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongtinPBLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlThongtinPBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtMota, javax.swing.GroupLayout.DEFAULT_SIZE, 228, Short.MAX_VALUE)
                    .addGroup(pnlThongtinPBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(txtTenPB, javax.swing.GroupLayout.DEFAULT_SIZE, 228, Short.MAX_VALUE)
                        .addComponent(jLabel5)
                        .addComponent(txtMaPB)
                        .addComponent(jLabel6)
                        .addGroup(pnlThongtinPBLayout.createSequentialGroup()
                            .addComponent(btnThemPB, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btnSuaPB, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(pnlThongtinPBLayout.createSequentialGroup()
                            .addComponent(btnXoaPB, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btnLammoiPB, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(58, Short.MAX_VALUE))
        );
        pnlThongtinPBLayout.setVerticalGroup(
            pnlThongtinPBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongtinPBLayout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtMaPB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTenPB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtMota, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addGroup(pnlThongtinPBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThemPB)
                    .addComponent(btnSuaPB))
                .addGap(18, 18, 18)
                .addGroup(pnlThongtinPBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnXoaPB)
                    .addComponent(btnLammoiPB))
                .addContainerGap(76, Short.MAX_VALUE))
        );

        jPanel1.add(pnlThongtinPB, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 14, 310, 415));

        pnlDanhsachPB.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Danh sách phòng ban", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N

        tblPhongban.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Mã phòng", "Tên phòng", "Mô tả"
            }
        ));
        tblPhongban.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPhongbanMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblPhongban);

        javax.swing.GroupLayout pnlDanhsachPBLayout = new javax.swing.GroupLayout(pnlDanhsachPB);
        pnlDanhsachPB.setLayout(pnlDanhsachPBLayout);
        pnlDanhsachPBLayout.setHorizontalGroup(
            pnlDanhsachPBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDanhsachPBLayout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(29, Short.MAX_VALUE))
        );
        pnlDanhsachPBLayout.setVerticalGroup(
            pnlDanhsachPBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDanhsachPBLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 347, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        jPanel1.add(pnlDanhsachPB, new org.netbeans.lib.awtextra.AbsoluteConstraints(342, 14, 520, 415));

        jTabbedPane1.addTab("Phòng Ban", jPanel1);

        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlDanhsachCV.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Danh sách chức vụ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlDanhsachCV.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTimkiemCV.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        lblTimkiemCV.setText("Tìm kiếm:");
        pnlDanhsachCV.add(lblTimkiemCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 42, 75, 28));

        txtTimkiemCV.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlDanhsachCV.add(txtTimkiemCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(96, 42, 365, 30));

        tblChucvu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Mã chức vụ", "Tên chức vụ", "Phụ cấp (VNĐ)"
            }
        ));
        tblChucvu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblChucvuMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblChucvu);

        pnlDanhsachCV.add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 84, 508, 450));

        lblTongCV.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTongCV.setText("Tổng số chức vụ: 0");
        pnlDanhsachCV.add(lblTongCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 580, 250, 28));

        jPanel2.add(pnlDanhsachCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 16, 540, 624));

        pnlThongtinCV.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin chức vụ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlThongtinCV.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblPhucapCV.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblPhucapCV.setText("Phụ cấp chức vụ:");
        pnlThongtinCV.add(lblPhucapCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 202, 200, 24));

        txtPhucapCV.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinCV.add(txtPhucapCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 232, 320, 32));

        lblMaCV.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblMaCV.setText("Mã chức vụ:");
        pnlThongtinCV.add(lblMaCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 42, 180, 24));

        txtMaCV.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinCV.add(txtMaCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 72, 320, 32));

        lblTenCV.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTenCV.setText("Tên chức vụ:");
        pnlThongtinCV.add(lblTenCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 122, 180, 24));

        txtTenCV.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        pnlThongtinCV.add(txtTenCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 152, 320, 32));

        btnLammoiCV.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnLammoiCV.setText("Làm mới");
        btnLammoiCV.addActionListener(this::btnLammoiCVActionPerformed);
        pnlThongtinCV.add(btnLammoiCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(188, 346, 152, 36));

        btnThemCV.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnThemCV.setText("Thêm");
        btnThemCV.addActionListener(this::btnThemCVActionPerformed);
        pnlThongtinCV.add(btnThemCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 296, 152, 36));

        btnSuaCV.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnSuaCV.setText("Sửa");
        btnSuaCV.addActionListener(this::btnSuaCVActionPerformed);
        pnlThongtinCV.add(btnSuaCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(188, 296, 152, 36));

        btnXoaCV.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        btnXoaCV.setText("Xóa");
        btnXoaCV.addActionListener(this::btnXoaCVActionPerformed);
        pnlThongtinCV.add(btnXoaCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 346, 152, 36));

        jPanel2.add(pnlThongtinCV, new org.netbeans.lib.awtextra.AbsoluteConstraints(576, 16, 364, 600));

        jTabbedPane1.addTab("Chức Vụ", jPanel2);

        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlThongtinca.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin ca làm", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N
        pnlThongtinca.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                pnlThongtincaMouseClicked(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel1.setText("Mã ca:");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel2.setText("Tên ca:");

        txtMaca.setEditable(false);
        txtMaca.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N

        txtTenca.setEditable(false);
        txtTenca.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel3.setText("Giờ ra:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel4.setText("Giờ vào:");

        txtGiora.setEditable(false);
        txtGiora.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N

        txtGiovao.setEditable(false);
        txtGiovao.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N

        javax.swing.GroupLayout pnlThongtincaLayout = new javax.swing.GroupLayout(pnlThongtinca);
        pnlThongtinca.setLayout(pnlThongtincaLayout);
        pnlThongtincaLayout.setHorizontalGroup(
            pnlThongtincaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongtincaLayout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(pnlThongtincaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlThongtincaLayout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtTenca, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlThongtincaLayout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(18, 18, 18)
                        .addComponent(txtMaca, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(186, 186, 186)
                .addGroup(pnlThongtincaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(4, 4, 4)
                .addGroup(pnlThongtincaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtGiovao, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtGiora, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(69, Short.MAX_VALUE))
        );
        pnlThongtincaLayout.setVerticalGroup(
            pnlThongtincaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongtincaLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(pnlThongtincaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtMaca, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(txtGiovao, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlThongtincaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtTenca, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(txtGiora, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(37, Short.MAX_VALUE))
        );

        jPanel3.add(pnlThongtinca, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 16, 920, 165));

        pnlDanhsachca.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Danh sách ca làm", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 20), new java.awt.Color(0, 0, 102))); // NOI18N

        tblCalamviec.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        tblCalamviec.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Mã ca", "Tên ca", "Giờ vào", "Giờ ra"
            }
        ));
        tblCalamviec.setRowHeight(25);
        tblCalamviec.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblCalamviecMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblCalamviec);

        javax.swing.GroupLayout pnlDanhsachcaLayout = new javax.swing.GroupLayout(pnlDanhsachca);
        pnlDanhsachca.setLayout(pnlDanhsachcaLayout);
        pnlDanhsachcaLayout.setHorizontalGroup(
            pnlDanhsachcaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDanhsachcaLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 867, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(27, Short.MAX_VALUE))
        );
        pnlDanhsachcaLayout.setVerticalGroup(
            pnlDanhsachcaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDanhsachcaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 365, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );

        jPanel3.add(pnlDanhsachca, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 210, 920, 430));

        jTabbedPane1.addTab("Ca Làm Việc", jPanel3);

        getContentPane().add(jTabbedPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, 967, 810));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void pnlThongtincaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_pnlThongtincaMouseClicked
        
    }//GEN-LAST:event_pnlThongtincaMouseClicked

    private void tblCalamviecMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblCalamviecMouseClicked
        int row = tblCalamviec.getSelectedRow();
        if (row >= 0) {
            txtMaca.setText(tblCalamviec.getValueAt(row, 0) != null ? tblCalamviec.getValueAt(row, 0).toString() : "");
            txtTenca.setText(tblCalamviec.getValueAt(row, 1) != null ? tblCalamviec.getValueAt(row, 1).toString() : "");
            txtGiovao.setText(tblCalamviec.getValueAt(row, 2) != null ? tblCalamviec.getValueAt(row, 2).toString() : "");
            txtGiora.setText(tblCalamviec.getValueAt(row, 3) != null ? tblCalamviec.getValueAt(row, 3).toString() : "");
        }
    }//GEN-LAST:event_tblCalamviecMouseClicked

    private void tblPhongbanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPhongbanMouseClicked
        int row = tblPhongban.getSelectedRow();
        if (row >= 0) {
            txtMaPB.setText(tblPhongban.getValueAt(row, 0) != null ? tblPhongban.getValueAt(row, 0).toString() : "");
            txtTenPB.setText(tblPhongban.getValueAt(row, 1) != null ? tblPhongban.getValueAt(row, 1).toString() : "");
            txtMota.setText(tblPhongban.getValueAt(row, 2) != null ? tblPhongban.getValueAt(row, 2).toString() : "");
            txtMaPB.setEditable(false);
        }
    }//GEN-LAST:event_tblPhongbanMouseClicked

    private void btnLammoiPBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLammoiPBActionPerformed
        clearFormPhongBan();
    }//GEN-LAST:event_btnLammoiPBActionPerformed

    private void btnThemPBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemPBActionPerformed
        String maPB = txtMaPB.getText().trim().toUpperCase();
        String tenPB = txtTenPB.getText().trim();
        String moTa = txtMota.getText().trim();
        if (maPB.isEmpty() || tenPB.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Mã phòng và Tên phòng!");
            return;
        }
        if (isExistsMaPB(maPB)) {
            JOptionPane.showMessageDialog(this, "Mã phòng ban '" + maPB + "' đã tồn tại!");
            txtMaPB.requestFocus();
            return;
        }

        String sql = "INSERT INTO PhongBan (MaPB, TenPB, MoTa) VALUES (?, ?, ?)";
        try (Connection conn = utils.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPB);
            ps.setString(2, tenPB);
            ps.setString(3, moTa.isEmpty() ? null : moTa);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Thêm phòng ban thành công!");
            loadPhongBanToTable();
            clearFormPhongBan();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm phòng ban: " + e.getMessage());
        }
    }//GEN-LAST:event_btnThemPBActionPerformed

    private void btnSuaPBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaPBActionPerformed
        String maPB = txtMaPB.getText().trim().toUpperCase();
        String tenPB = txtTenPB.getText().trim();
        String moTa = txtMota.getText().trim();

        if (maPB.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phòng ban cần sửa!");
            return;
        }
        if (tenPB.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên phòng không được để trống!");
            txtTenPB.requestFocus();
            return;
        }

        String sql = "UPDATE PhongBan SET TenPB = ?, MoTa = ? WHERE MaPB = ?";
        try (Connection conn = utils.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenPB);
            ps.setString(2, moTa.isEmpty() ? null : moTa);
            ps.setString(3, maPB);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Cập nhật phòng ban thành công!");
                loadPhongBanToTable();
                clearFormPhongBan();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phòng ban cần sửa!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi sửa phòng ban: " + e.getMessage());
        }
    }//GEN-LAST:event_btnSuaPBActionPerformed

    private void btnXoaPBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaPBActionPerformed
        String maPB = txtMaPB.getText().trim().toUpperCase();
        if (maPB.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phòng ban cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa phòng ban '" + maPB + "' không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM PhongBan WHERE MaPB = ?";
        try (Connection conn = utils.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPB);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Xóa phòng ban thành công!");
                loadPhongBanToTable();
                clearFormPhongBan();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phòng ban cần xóa!");
            }
        } catch (java.sql.SQLException e) {
            if (e.getErrorCode() == 547) {
                JOptionPane.showMessageDialog(this, "Không thể xóa vì phòng ban đang có nhân viên!");
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi xóa phòng ban: " + e.getMessage());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi xóa phòng ban: " + e.getMessage());
        }
    }//GEN-LAST:event_btnXoaPBActionPerformed

    private void tblChucvuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblChucvuMouseClicked
        int viewRow = tblChucvu.getSelectedRow();
        if (viewRow >= 0) {
            int modelRow = tblChucvu.convertRowIndexToModel(viewRow);
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblChucvu.getModel();

            Object maVal = model.getValueAt(modelRow, 0);
            Object tenVal = model.getValueAt(modelRow, 1);
            Object phuCapVal = model.getValueAt(modelRow, 2);

            txtMaCV.setText(maVal != null ? maVal.toString() : "");
            txtTenCV.setText(tenVal != null ? tenVal.toString() : "");
            txtPhucapCV.setText(phuCapVal != null ? phuCapVal.toString() : "0");
            txtMaCV.setEditable(false);
        }
    }//GEN-LAST:event_tblChucvuMouseClicked

    private void btnLammoiCVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLammoiCVActionPerformed
        clearFormChucVu();
    }//GEN-LAST:event_btnLammoiCVActionPerformed

    private void btnThemCVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemCVActionPerformed
        String maCV = txtMaCV.getText().trim().toUpperCase();
        String tenCV = txtTenCV.getText().trim();
        String phuCapStr = txtPhucapCV.getText().trim().replace(",", "").replace(" ", "");

        if (maCV.isEmpty() || tenCV.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Mã chức vụ và Tên chức vụ!");
            return;
        }
        if (isExistsMaCV(maCV)) {
            javax.swing.JOptionPane.showMessageDialog(this, "Mã chức vụ '" + maCV + "' đã tồn tại!");
            txtMaCV.requestFocus();
            return;
        }

        double phuCap = 0;
        if (!phuCapStr.isEmpty()) {
            try {
                phuCap = Double.parseDouble(phuCapStr);
                if (phuCap < 0) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Phụ cấp chức vụ không được âm!");
                    txtPhucapCV.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                javax.swing.JOptionPane.showMessageDialog(this, "Phụ cấp chức vụ phải là số hợp lệ!");
                txtPhucapCV.requestFocus();
                return;
            }
        }

        String sql = "INSERT INTO ChucVu (MaCV, TenCV, PhuCapChucVu) VALUES (?, ?, ?)";
        try (java.sql.Connection conn = utils.DBConnection.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maCV);
            ps.setString(2, tenCV);
            ps.setDouble(3, phuCap);
            ps.executeUpdate();

            javax.swing.JOptionPane.showMessageDialog(this, "Thêm chức vụ thành công!");
            loadChucVuToTable();
            clearFormChucVu();
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Lỗi thêm chức vụ: " + e.getMessage());
        }
    }//GEN-LAST:event_btnThemCVActionPerformed

    private void btnSuaCVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaCVActionPerformed
        String maCV = txtMaCV.getText().trim().toUpperCase();
        String tenCV = txtTenCV.getText().trim();
        String phuCapStr = txtPhucapCV.getText().trim().replace(",", "").replace(" ", "");

        if (maCV.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng chọn chức vụ cần sửa!");
            return;
        }
        if (tenCV.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Tên chức vụ không được để trống!");
            txtTenCV.requestFocus();
            return;
        }

        double phuCap = 0;
        if (!phuCapStr.isEmpty()) {
            try {
                phuCap = Double.parseDouble(phuCapStr);
                if (phuCap < 0) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Phụ cấp chức vụ không được âm!");
                    txtPhucapCV.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                javax.swing.JOptionPane.showMessageDialog(this, "Phụ cấp chức vụ phải là số hợp lệ!");
                txtPhucapCV.requestFocus();
                return;
            }
        }

        String sql = "UPDATE ChucVu SET TenCV = ?, PhuCapChucVu = ? WHERE MaCV = ?";
        try (java.sql.Connection conn = utils.DBConnection.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenCV);
            ps.setDouble(2, phuCap);
            ps.setString(3, maCV);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                javax.swing.JOptionPane.showMessageDialog(this, "Cập nhật chức vụ thành công!");
                loadChucVuToTable();
                clearFormChucVu();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Không tìm thấy chức vụ cần sửa!");
            }
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Lỗi sửa chức vụ: " + e.getMessage());
        }
    }//GEN-LAST:event_btnSuaCVActionPerformed

    private void btnXoaCVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaCVActionPerformed
        String maCV = txtMaCV.getText().trim().toUpperCase();
        if (maCV.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng chọn chức vụ cần xóa!");
            return;
        }

        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa chức vụ '" + maCV + "' không?",
                "Xác nhận xóa",
                javax.swing.JOptionPane.YES_NO_OPTION
        );
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM ChucVu WHERE MaCV = ?";
        try (java.sql.Connection conn = utils.DBConnection.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maCV);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                javax.swing.JOptionPane.showMessageDialog(this, "Xóa chức vụ thành công!");
                loadChucVuToTable();
                clearFormChucVu();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Không tìm thấy chức vụ cần xóa!");
            }
        } catch (java.sql.SQLException e) {
            if (e.getErrorCode() == 547) {
                javax.swing.JOptionPane.showMessageDialog(this, "Không thể xóa vì chức vụ đang có nhân viên!");
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Lỗi xóa chức vụ: " + e.getMessage());
            }
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Lỗi xóa chức vụ: " + e.getMessage());
        }
    }//GEN-LAST:event_btnXoaCVActionPerformed
    
    private void loadChucVuToTable() {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblChucvu.getModel();
        model.setRowCount(0);

        String sql = "SELECT MaCV, TenCV, PhuCapChucVu FROM ChucVu ORDER BY MaCV";
        try (java.sql.Connection conn = utils.DBConnection.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {

            java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
            while (rs.next()) {
                Object rawPhuCap = rs.getObject("PhuCapChucVu");
                double phuCap = rawPhuCap == null ? 0 : rs.getDouble("PhuCapChucVu");
                String phuCapHienThi = (phuCap % 1 == 0) ? df.format((long) phuCap) : df.format(phuCap);

                model.addRow(new Object[]{
                    rs.getString("MaCV"),
                    rs.getString("TenCV"),
                    phuCapHienThi
                });
            }
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Lỗi tải danh sách chức vụ: " + e.getMessage());
        }

        if (tblChucvu.getRowSorter() instanceof javax.swing.table.TableRowSorter) {
            filterChucVu();
        } else {
            lblTongCV.setText("Tổng số chức vụ: " + tblChucvu.getRowCount());
        }
    }
    
    private void styleTableChucVu() {
        java.awt.Font cellFont = new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14);
        java.awt.Font headerFont = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14);
        tblChucvu.setFont(cellFont);
        tblChucvu.setRowHeight(28);
        tblChucvu.getTableHeader().setFont(headerFont);
    }

    private void initSearchChucVu() {
        txtTimkiemCV.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterChucVu();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterChucVu();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterChucVu();
            }
        });
    }

    private void filterChucVu() {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblChucvu.getModel();
        javax.swing.table.TableRowSorter<javax.swing.table.DefaultTableModel> sorter;
        if (tblChucvu.getRowSorter() instanceof javax.swing.table.TableRowSorter) {
            sorter = (javax.swing.table.TableRowSorter<javax.swing.table.DefaultTableModel>) tblChucvu.getRowSorter();
        } else {
            sorter = new javax.swing.table.TableRowSorter<>(model);
            tblChucvu.setRowSorter(sorter);
        }

        String keyword = txtTimkiemCV.getText().trim();
        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(javax.swing.RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(keyword), 0, 1, 2
            ));
        }

        lblTongCV.setText("Tổng số chức vụ: " + tblChucvu.getRowCount());
    }

    private void clearFormChucVu() {
        txtMaCV.setText("");
        txtTenCV.setText("");
        txtPhucapCV.setText("");
        txtMaCV.setEditable(true);
        tblChucvu.clearSelection();
        txtMaCV.requestFocus();
    }

    private boolean isExistsMaCV(String maCV) {
        String sql = "SELECT 1 FROM ChucVu WHERE MaCV = ?";
        try (java.sql.Connection conn = utils.DBConnection.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maCV);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Lỗi kiểm tra mã chức vụ: " + e.getMessage());
            return true;
        }
    }
    
    private void loadCaLamViecToTable() {
        DefaultTableModel model = (DefaultTableModel) tblCalamviec.getModel();
        model.setRowCount(0); // Xóa dòng cũ trước khi nạp lại

        String sql = "SELECT MaCa, TenCa, GioVao, GioRa FROM CaLamViec";
        // Thay ketNoi() bằng hàm kết nối SQL Server / MySQL sẵn có trong project của bạn
        try (Connection conn = utils.DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                    rs.getString("MaCa"),
                    rs.getString("TenCa"),
                    rs.getString("GioVao"),
                    rs.getString("GioRa")
                };
                model.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách ca làm việc: " + e.getMessage());
        }   
    }
    private void styleTableCaLamViec() {
        java.awt.Font cellFont = new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14);
        java.awt.Font headerFont = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14);
        tblCalamviec.setFont(cellFont);
        tblCalamviec.setRowHeight(28);
        tblCalamviec.getTableHeader().setFont(headerFont);
    }
    private void loadPhongBanToTable() {
        DefaultTableModel model = (DefaultTableModel) tblPhongban.getModel();
        model.setRowCount(0);

        String sql = "SELECT MaPB, TenPB, MoTa FROM PhongBan ORDER BY MaPB";
        try (Connection conn = utils.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("MaPB"),
                    rs.getString("TenPB"),
                    rs.getString("MoTa")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách phòng ban: " + e.getMessage());
        }
    }

    private void styleTablePhongBan() {
        java.awt.Font cellFont = new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14);
        java.awt.Font headerFont = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14);
        tblPhongban.setFont(cellFont);
        tblPhongban.setRowHeight(28);
        tblPhongban.getTableHeader().setFont(headerFont);
    }

    private void clearFormPhongBan() {
        txtMaPB.setText("");
        txtTenPB.setText("");
        txtMota.setText("");
        txtMaPB.setEditable(true);
        tblPhongban.clearSelection();
        txtMaPB.requestFocus();
    }

    private boolean isExistsMaPB(String maPB) {
        String sql = "SELECT 1 FROM PhongBan WHERE MaPB = ?";
        try (Connection conn = utils.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPB);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi kiểm tra mã phòng ban: " + e.getMessage());
            return true;
        }
    }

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
        

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new DanhMucForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLammoiCV;
    private javax.swing.JButton btnLammoiPB;
    private javax.swing.JButton btnSuaCV;
    private javax.swing.JButton btnSuaPB;
    private javax.swing.JButton btnThemCV;
    private javax.swing.JButton btnThemPB;
    private javax.swing.JButton btnXoaCV;
    private javax.swing.JButton btnXoaPB;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblMaCV;
    private javax.swing.JLabel lblPhucapCV;
    private javax.swing.JLabel lblTenCV;
    private javax.swing.JLabel lblTimkiemCV;
    private javax.swing.JLabel lblTongCV;
    private javax.swing.JPanel pnlDanhsachCV;
    private javax.swing.JPanel pnlDanhsachPB;
    private javax.swing.JPanel pnlDanhsachca;
    private javax.swing.JPanel pnlThongtinCV;
    private javax.swing.JPanel pnlThongtinPB;
    private javax.swing.JPanel pnlThongtinca;
    private javax.swing.JTable tblCalamviec;
    private javax.swing.JTable tblChucvu;
    private javax.swing.JTable tblPhongban;
    private javax.swing.JTextField txtGiora;
    private javax.swing.JTextField txtGiovao;
    private javax.swing.JTextField txtMaCV;
    private javax.swing.JTextField txtMaPB;
    private javax.swing.JTextField txtMaca;
    private javax.swing.JTextField txtMota;
    private javax.swing.JTextField txtPhucapCV;
    private javax.swing.JTextField txtTenCV;
    private javax.swing.JTextField txtTenPB;
    private javax.swing.JTextField txtTenca;
    private javax.swing.JTextField txtTimkiemCV;
    // End of variables declaration//GEN-END:variables
}
