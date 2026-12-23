package com.nhom9.cinema.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Màn hình Quản lý Phim (hỗ trợ kéo thả trong tab Design của NetBeans).
 */
public class MovieManagementPanel extends javax.swing.JPanel {

    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private int nextId = 5;

    public MovieManagementPanel() {
        initComponents();
        tableModel = (DefaultTableModel) tblPhim.getModel();
        rowSorter = new TableRowSorter<>(tableModel);
        tblPhim.setRowSorter(rowSorter);
        loadSampleData();
    }

    private void loadSampleData() {
        tableModel.addRow(new Object[]{"PH-001", "Avatar: Dòng chảy của nước", "Khoa học viễn tưởng", 192, "James Cameron", "Đang chiếu"});
        tableModel.addRow(new Object[]{"PH-002", "Đất Rừng Phương Nam", "Tình cảm", 110, "Nguyễn Quang Dũng", "Đang chiếu"});
        tableModel.addRow(new Object[]{"PH-003", "Conan: Tàu Ngầm Sắt Màu Đen", "Hoạt hình", 109, "Yuzuru Tachikawa", "Đang chiếu"});
        tableModel.addRow(new Object[]{"PH-004", "Oppenheimer", "Hành động", 180, "Christopher Nolan", "Sắp chiếu"});
    }

    private void clearForm() {
        txtMaPhim.setText("");
        txtTenPhim.setText("");
        cboTheLoai.setSelectedIndex(0);
        spnThoiLuong.setValue(120);
        txtDaoDien.setText("");
        cboTrangThai.setSelectedIndex(0);
        tblPhim.clearSelection();
    }

    public List<String> getMovieTitles() {
        List<String> titles = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            titles.add(String.valueOf(tableModel.getValueAt(i, 1)));
        }
        return titles;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlSearch = new javax.swing.JPanel();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTimKiem = new javax.swing.JButton();
        btnTaiLai = new javax.swing.JButton();
        scrPhim = new javax.swing.JScrollPane();
        tblPhim = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        pnlFormTop = new javax.swing.JPanel();
        pnlLabels = new javax.swing.JPanel();
        lblMaPhim = new javax.swing.JLabel();
        lblTenPhim = new javax.swing.JLabel();
        lblTheLoai = new javax.swing.JLabel();
        lblThoiLuong = new javax.swing.JLabel();
        lblDaoDien = new javax.swing.JLabel();
        lblTrangThai = new javax.swing.JLabel();
        pnlInputs = new javax.swing.JPanel();
        txtMaPhim = new javax.swing.JTextField();
        txtTenPhim = new javax.swing.JTextField();
        cboTheLoai = new javax.swing.JComboBox<>();
        spnThoiLuong = new javax.swing.JSpinner();
        txtDaoDien = new javax.swing.JTextField();
        cboTrangThai = new javax.swing.JComboBox<>();
        pnlButtons = new javax.swing.JPanel();
        pnlBtnGrid = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new java.awt.BorderLayout(10, 10));

        pnlSearch.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        pnlSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 6));

        lblTimKiem.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTimKiem.setText("Tìm kiếm:");
        pnlSearch.add(lblTimKiem);

        txtTimKiem.setColumns(24);
        txtTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });
        pnlSearch.add(txtTimKiem);

        btnTimKiem.setBackground(new java.awt.Color(25, 124, 168));
        btnTimKiem.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnTimKiem.setForeground(new java.awt.Color(255, 255, 255));
        btnTimKiem.setText("Lọc / Tìm");
        btnTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimKiemActionPerformed(evt);
            }
        });
        pnlSearch.add(btnTimKiem);

        btnTaiLai.setText("Hiện tất cả");
        btnTaiLai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaiLaiActionPerformed(evt);
            }
        });
        pnlSearch.add(btnTaiLai);

        add(pnlSearch, java.awt.BorderLayout.PAGE_START);

        tblPhim.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã phim", "Tên phim", "Thể loại", "Thời lượng (phút)", "Đạo diễn", "Trạng thái"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPhim.setRowHeight(26);
        tblPhim.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblPhim.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPhimMouseClicked(evt);
            }
        });
        scrPhim.setViewportView(tblPhim);

        add(scrPhim, java.awt.BorderLayout.CENTER);

        pnlForm.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin phim", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 13)), javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10))); // NOI18N
        pnlForm.setPreferredSize(new java.awt.Dimension(310, 0));
        pnlForm.setLayout(new java.awt.BorderLayout(0, 14));

        pnlFormTop.setLayout(new java.awt.BorderLayout(10, 0));

        pnlLabels.setLayout(new java.awt.GridLayout(6, 1, 0, 10));

        lblMaPhim.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMaPhim.setText("Mã phim");
        pnlLabels.add(lblMaPhim);

        lblTenPhim.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTenPhim.setText("Tên phim");
        pnlLabels.add(lblTenPhim);

        lblTheLoai.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTheLoai.setText("Thể loại");
        pnlLabels.add(lblTheLoai);

        lblThoiLuong.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblThoiLuong.setText("Thời lượng");
        pnlLabels.add(lblThoiLuong);

        lblDaoDien.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblDaoDien.setText("Đạo diễn");
        pnlLabels.add(lblDaoDien);

        lblTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTrangThai.setText("Trạng thái");
        pnlLabels.add(lblTrangThai);

        pnlFormTop.add(pnlLabels, java.awt.BorderLayout.LINE_START);

        pnlInputs.setLayout(new java.awt.GridLayout(6, 1, 0, 10));

        txtMaPhim.setEditable(false);
        pnlInputs.add(txtMaPhim);
        pnlInputs.add(txtTenPhim);

        cboTheLoai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hành động", "Tình cảm", "Kinh dị", "Hoạt hình", "Hài", "Khoa học viễn tưởng" }));
        pnlInputs.add(cboTheLoai);

        spnThoiLuong.setModel(new javax.swing.SpinnerNumberModel(120, 30, 360, 5));
        pnlInputs.add(spnThoiLuong);
        pnlInputs.add(txtDaoDien);

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đang chiếu", "Sắp chiếu", "Ngừng chiếu" }));
        pnlInputs.add(cboTrangThai);

        pnlFormTop.add(pnlInputs, java.awt.BorderLayout.CENTER);

        pnlForm.add(pnlFormTop, java.awt.BorderLayout.PAGE_START);

        pnlButtons.setLayout(new java.awt.BorderLayout());

        pnlBtnGrid.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        btnThem.setBackground(new java.awt.Color(43, 124, 233));
        btnThem.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnThem.setForeground(new java.awt.Color(255, 255, 255));
        btnThem.setText("+ Thêm phim");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });
        pnlBtnGrid.add(btnThem);

        btnSua.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSua.setText("Cập nhật");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });
        pnlBtnGrid.add(btnSua);

        btnXoa.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnXoa.setForeground(new java.awt.Color(198, 40, 40));
        btnXoa.setText("Xóa phim");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });
        pnlBtnGrid.add(btnXoa);

        btnLamMoi.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnLamMoi.setText("Làm mới");
        btnLamMoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLamMoiActionPerformed(evt);
            }
        });
        pnlBtnGrid.add(btnLamMoi);

        pnlButtons.add(pnlBtnGrid, java.awt.BorderLayout.PAGE_START);

        pnlForm.add(pnlButtons, java.awt.BorderLayout.CENTER);

        add(pnlForm, java.awt.BorderLayout.LINE_END);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimKiemActionPerformed
        String keyword = txtTimKiem.getText().trim();
        if (keyword.isEmpty()) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(keyword)));
        }
    }//GEN-LAST:event_btnTimKiemActionPerformed

    private void btnTaiLaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiLaiActionPerformed
        txtTimKiem.setText("");
        rowSorter.setRowFilter(null);
    }//GEN-LAST:event_btnTaiLaiActionPerformed

    private void tblPhimMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPhimMouseClicked
        int viewRow = tblPhim.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = tblPhim.convertRowIndexToModel(viewRow);
        txtMaPhim.setText(String.valueOf(tableModel.getValueAt(modelRow, 0)));
        txtTenPhim.setText(String.valueOf(tableModel.getValueAt(modelRow, 1)));
        cboTheLoai.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 2)));
        spnThoiLuong.setValue(Integer.parseInt(String.valueOf(tableModel.getValueAt(modelRow, 3))));
        txtDaoDien.setText(String.valueOf(tableModel.getValueAt(modelRow, 4)));
        cboTrangThai.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 5)));
    }//GEN-LAST:event_tblPhimMouseClicked

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        String tenPhim = txtTenPhim.getText().trim();
        String daoDien = txtDaoDien.getText().trim();
        if (tenPhim.isEmpty() || daoDien.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Tên phim và Đạo diễn!");
            return;
        }
        String maPhim = String.format("PH-%03d", nextId++);
        tableModel.addRow(new Object[]{
            maPhim, tenPhim, cboTheLoai.getSelectedItem(),
            spnThoiLuong.getValue(), daoDien, cboTrangThai.getSelectedItem()
        });
        clearForm();
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        int viewRow = tblPhim.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 phim trong bảng để cập nhật!");
            return;
        }
        int modelRow = tblPhim.convertRowIndexToModel(viewRow);
        tableModel.setValueAt(txtTenPhim.getText().trim(), modelRow, 1);
        tableModel.setValueAt(cboTheLoai.getSelectedItem(), modelRow, 2);
        tableModel.setValueAt(spnThoiLuong.getValue(), modelRow, 3);
        tableModel.setValueAt(txtDaoDien.getText().trim(), modelRow, 4);
        tableModel.setValueAt(cboTrangThai.getSelectedItem(), modelRow, 5);
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        int viewRow = tblPhim.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 phim trong bảng để xóa!");
            return;
        }
        int modelRow = tblPhim.convertRowIndexToModel(viewRow);
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận xóa phim đang chọn?", "Xóa phim", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tableModel.removeRow(modelRow);
            clearForm();
        }
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        clearForm();
    }//GEN-LAST:event_btnLamMoiActionPerformed

    public static void main(String[] args) {
        com.formdev.flatlaf.FlatLightLaf.setup();
        javax.swing.SwingUtilities.invokeLater(() -> {
            javax.swing.JFrame frame = new javax.swing.JFrame("Quản lý Phim");
            frame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
            frame.add(new MovieManagementPanel());
            frame.setSize(1000, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnTaiLai;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboTheLoai;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JLabel lblDaoDien;
    private javax.swing.JLabel lblMaPhim;
    private javax.swing.JLabel lblTenPhim;
    private javax.swing.JLabel lblTheLoai;
    private javax.swing.JLabel lblThoiLuong;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JPanel pnlBtnGrid;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlFormTop;
    private javax.swing.JPanel pnlInputs;
    private javax.swing.JPanel pnlLabels;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JScrollPane scrPhim;
    private javax.swing.JSpinner spnThoiLuong;
    private javax.swing.JTable tblPhim;
    private javax.swing.JTextField txtDaoDien;
    private javax.swing.JTextField txtMaPhim;
    private javax.swing.JTextField txtTenPhim;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
