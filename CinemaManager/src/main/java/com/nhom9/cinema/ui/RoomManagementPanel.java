package com.nhom9.cinema.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Màn hình Quản lý Phòng chiếu (hỗ trợ kéo thả trong tab Design của NetBeans).
 */
public class RoomManagementPanel extends javax.swing.JPanel {

    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private int nextId = 5;

    public RoomManagementPanel() {
        initComponents();
        tableModel = (DefaultTableModel) tblPhong.getModel();
        rowSorter = new TableRowSorter<>(tableModel);
        tblPhong.setRowSorter(rowSorter);
        loadSampleData();
    }

    private void loadSampleData() {
        tableModel.addRow(new Object[]{"P01", "Phòng 01", "IMAX", 10, 14, 140, "Hoạt động"});
        tableModel.addRow(new Object[]{"P02", "Phòng 02", "Standard", 8, 10, 80, "Hoạt động"});
        tableModel.addRow(new Object[]{"P03", "Phòng 03", "Standard", 8, 12, 96, "Hoạt động"});
        tableModel.addRow(new Object[]{"P04", "Phòng 04", "3D VIP", 8, 10, 80, "Hoạt động"});
    }

    private void updateTotalSeats() {
        int rows = (Integer) spnSoHang.getValue();
        int cols = (Integer) spnSoCot.getValue();
        lblTongGhe.setText((rows * cols) + " ghế");
    }

    private void clearForm() {
        txtMaPhong.setText("");
        txtTenPhong.setText("");
        cboLoaiPhong.setSelectedIndex(0);
        spnSoHang.setValue(8);
        spnSoCot.setValue(10);
        updateTotalSeats();
        cboTrangThai.setSelectedIndex(0);
        tblPhong.clearSelection();
    }

    public List<String> getRoomNames() {
        List<String> rooms = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            rooms.add(tableModel.getValueAt(i, 1) + " (" + tableModel.getValueAt(i, 2) + ")");
        }
        return rooms;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlSearch = new javax.swing.JPanel();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTimKiem = new javax.swing.JButton();
        btnTaiLai = new javax.swing.JButton();
        scrPhong = new javax.swing.JScrollPane();
        tblPhong = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        pnlFormTop = new javax.swing.JPanel();
        pnlLabels = new javax.swing.JPanel();
        lblMaPhong = new javax.swing.JLabel();
        lblTenPhong = new javax.swing.JLabel();
        lblLoaiPhong = new javax.swing.JLabel();
        lblSoHang = new javax.swing.JLabel();
        lblSoCot = new javax.swing.JLabel();
        lblTongGheTitle = new javax.swing.JLabel();
        lblTrangThai = new javax.swing.JLabel();
        pnlInputs = new javax.swing.JPanel();
        txtMaPhong = new javax.swing.JTextField();
        txtTenPhong = new javax.swing.JTextField();
        cboLoaiPhong = new javax.swing.JComboBox<>();
        spnSoHang = new javax.swing.JSpinner();
        spnSoCot = new javax.swing.JSpinner();
        lblTongGhe = new javax.swing.JLabel();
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
        lblTimKiem.setText("Tìm phòng:");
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

        tblPhong.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã phòng", "Tên phòng", "Loại phòng", "Số hàng", "Ghế/hàng", "Tổng ghế", "Trạng thái"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPhong.setRowHeight(26);
        tblPhong.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblPhong.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPhongMouseClicked(evt);
            }
        });
        scrPhong.setViewportView(tblPhong);

        add(scrPhong, java.awt.BorderLayout.CENTER);

        pnlForm.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin phòng chiếu", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 13)), javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10))); // NOI18N
        pnlForm.setPreferredSize(new java.awt.Dimension(310, 0));
        pnlForm.setLayout(new java.awt.BorderLayout(0, 14));

        pnlFormTop.setLayout(new java.awt.BorderLayout(10, 0));

        pnlLabels.setLayout(new java.awt.GridLayout(7, 1, 0, 10));

        lblMaPhong.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMaPhong.setText("Mã phòng");
        pnlLabels.add(lblMaPhong);

        lblTenPhong.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTenPhong.setText("Tên phòng");
        pnlLabels.add(lblTenPhong);

        lblLoaiPhong.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblLoaiPhong.setText("Loại phòng");
        pnlLabels.add(lblLoaiPhong);

        lblSoHang.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSoHang.setText("Số hàng ghế");
        pnlLabels.add(lblSoHang);

        lblSoCot.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSoCot.setText("Ghế/hàng");
        pnlLabels.add(lblSoCot);

        lblTongGheTitle.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTongGheTitle.setText("Tổng ghế");
        pnlLabels.add(lblTongGheTitle);

        lblTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTrangThai.setText("Trạng thái");
        pnlLabels.add(lblTrangThai);

        pnlFormTop.add(pnlLabels, java.awt.BorderLayout.LINE_START);

        pnlInputs.setLayout(new java.awt.GridLayout(7, 1, 0, 10));

        txtMaPhong.setEditable(false);
        pnlInputs.add(txtMaPhong);
        pnlInputs.add(txtTenPhong);

        cboLoaiPhong.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Standard", "3D VIP", "IMAX", "4DX" }));
        pnlInputs.add(cboLoaiPhong);

        spnSoHang.setModel(new javax.swing.SpinnerNumberModel(8, 3, 20, 1));
        spnSoHang.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                spnSoGheStateChanged(evt);
            }
        });
        pnlInputs.add(spnSoHang);

        spnSoCot.setModel(new javax.swing.SpinnerNumberModel(10, 4, 25, 1));
        spnSoCot.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                spnSoGheStateChanged(evt);
            }
        });
        pnlInputs.add(spnSoCot);

        lblTongGhe.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTongGhe.setForeground(new java.awt.Color(43, 124, 233));
        lblTongGhe.setText("80 ghế");
        pnlInputs.add(lblTongGhe);

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hoạt động", "Bảo trì" }));
        pnlInputs.add(cboTrangThai);

        pnlFormTop.add(pnlInputs, java.awt.BorderLayout.CENTER);

        pnlForm.add(pnlFormTop, java.awt.BorderLayout.PAGE_START);

        pnlButtons.setLayout(new java.awt.BorderLayout());

        pnlBtnGrid.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        btnThem.setBackground(new java.awt.Color(43, 124, 233));
        btnThem.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnThem.setForeground(new java.awt.Color(255, 255, 255));
        btnThem.setText("+ Thêm phòng");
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
        btnXoa.setText("Xóa phòng");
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

    private void spnSoGheStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_spnSoGheStateChanged
        updateTotalSeats();
    }//GEN-LAST:event_spnSoGheStateChanged

    private void tblPhongMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPhongMouseClicked
        int viewRow = tblPhong.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = tblPhong.convertRowIndexToModel(viewRow);
        txtMaPhong.setText(String.valueOf(tableModel.getValueAt(modelRow, 0)));
        txtTenPhong.setText(String.valueOf(tableModel.getValueAt(modelRow, 1)));
        cboLoaiPhong.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 2)));
        spnSoHang.setValue(Integer.parseInt(String.valueOf(tableModel.getValueAt(modelRow, 3))));
        spnSoCot.setValue(Integer.parseInt(String.valueOf(tableModel.getValueAt(modelRow, 4))));
        updateTotalSeats();
        cboTrangThai.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 6)));
    }//GEN-LAST:event_tblPhongMouseClicked

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        String tenPhong = txtTenPhong.getText().trim();
        if (tenPhong.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Tên phòng chiếu!");
            return;
        }
        int rows = (Integer) spnSoHang.getValue();
        int cols = (Integer) spnSoCot.getValue();
        String maPhong = String.format("P%02d", nextId++);
        tableModel.addRow(new Object[]{
            maPhong, tenPhong, cboLoaiPhong.getSelectedItem(),
            rows, cols, rows * cols, cboTrangThai.getSelectedItem()
        });
        clearForm();
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        int viewRow = tblPhong.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 phòng trong bảng để cập nhật!");
            return;
        }
        int rows = (Integer) spnSoHang.getValue();
        int cols = (Integer) spnSoCot.getValue();
        int modelRow = tblPhong.convertRowIndexToModel(viewRow);
        tableModel.setValueAt(txtTenPhong.getText().trim(), modelRow, 1);
        tableModel.setValueAt(cboLoaiPhong.getSelectedItem(), modelRow, 2);
        tableModel.setValueAt(rows, modelRow, 3);
        tableModel.setValueAt(cols, modelRow, 4);
        tableModel.setValueAt(rows * cols, modelRow, 5);
        tableModel.setValueAt(cboTrangThai.getSelectedItem(), modelRow, 6);
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        int viewRow = tblPhong.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 phòng trong bảng để xóa!");
            return;
        }
        int modelRow = tblPhong.convertRowIndexToModel(viewRow);
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận xóa phòng đang chọn?", "Xóa phòng", JOptionPane.YES_NO_OPTION);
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
            javax.swing.JFrame frame = new javax.swing.JFrame("Quản lý Phòng chiếu");
            frame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
            frame.add(new RoomManagementPanel());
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
    private javax.swing.JComboBox<String> cboLoaiPhong;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JLabel lblLoaiPhong;
    private javax.swing.JLabel lblMaPhong;
    private javax.swing.JLabel lblSoCot;
    private javax.swing.JLabel lblSoHang;
    private javax.swing.JLabel lblTenPhong;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JLabel lblTongGhe;
    private javax.swing.JLabel lblTongGheTitle;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JPanel pnlBtnGrid;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlFormTop;
    private javax.swing.JPanel pnlInputs;
    private javax.swing.JPanel pnlLabels;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JScrollPane scrPhong;
    private javax.swing.JSpinner spnSoCot;
    private javax.swing.JSpinner spnSoHang;
    private javax.swing.JTable tblPhong;
    private javax.swing.JTextField txtMaPhong;
    private javax.swing.JTextField txtTenPhong;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
