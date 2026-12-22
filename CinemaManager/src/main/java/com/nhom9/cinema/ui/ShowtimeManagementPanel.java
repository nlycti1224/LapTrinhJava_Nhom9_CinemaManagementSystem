package com.nhom9.cinema.ui;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Màn hình Quản lý Suất chiếu (hỗ trợ kéo thả trong tab Design của NetBeans).
 */
public class ShowtimeManagementPanel extends javax.swing.JPanel {

    private static final NumberFormat CURRENCY_FMT = NumberFormat.getInstance(new Locale("vi", "VN"));

    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private int nextId = 7;

    public ShowtimeManagementPanel() {
        initComponents();
        tableModel = (DefaultTableModel) tblSuatChieu.getModel();
        rowSorter = new TableRowSorter<>(tableModel);
        tblSuatChieu.setRowSorter(rowSorter);
        loadSampleData();
    }

    private void loadSampleData() {
        tableModel.addRow(new Object[]{"SC-001", "Avatar: Dòng chảy của nước", "Phòng 01 (IMAX)", "14/12/2026", "09:00", formatPrice(120000), "Đang chiếu"});
        tableModel.addRow(new Object[]{"SC-002", "Đất Rừng Phương Nam", "Phòng 02 (Standard)", "14/12/2026", "16:15", formatPrice(85000), "Sắp chiếu"});
        tableModel.addRow(new Object[]{"SC-003", "Conan: Tàu Ngầm Sắt Màu Đen", "Phòng 04 (3D VIP)", "14/12/2026", "19:45", formatPrice(110000), "Sắp chiếu"});
        tableModel.addRow(new Object[]{"SC-004", "Oppenheimer", "Phòng 01 (IMAX)", "14/12/2026", "21:00", formatPrice(140000), "Sắp chiếu"});
        tableModel.addRow(new Object[]{"SC-005", "Avatar: Dòng chảy của nước", "Phòng 03 (Standard)", "14/12/2026", "13:30", formatPrice(85000), "Sắp chiếu"});
        tableModel.addRow(new Object[]{"SC-006", "Conan: Tàu Ngầm Sắt Màu Đen", "Phòng 02 (Standard)", "14/12/2026", "10:30", formatPrice(75000), "Đã kết thúc"});
    }

    private String formatPrice(int price) {
        return CURRENCY_FMT.format(price) + "đ";
    }

    private int parsePrice(String formatted) {
        String digits = formatted.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? 120000 : Integer.parseInt(digits);
    }

    private void clearForm() {
        txtMaSuat.setText("");
        if (cboPhim.getItemCount() > 0) {
            cboPhim.setSelectedIndex(0);
        }
        if (cboPhong.getItemCount() > 0) {
            cboPhong.setSelectedIndex(0);
        }
        txtNgayChieu.setText("14/12/2026");
        txtGioBatDau.setText("18:30");
        spnGiaVe.setValue(120000);
        cboTrangThai.setSelectedIndex(0);
        tblSuatChieu.clearSelection();
    }

    public void refreshDropdowns(List<String> movies, List<String> rooms) {
        Object selMovie = cboPhim.getSelectedItem();
        Object selFilterMovie = cboLocPhim.getSelectedItem();
        cboPhim.removeAllItems();
        cboLocPhim.removeAllItems();
        cboLocPhim.addItem("Tất cả phim");
        for (String movie : movies) {
            cboPhim.addItem(movie);
            cboLocPhim.addItem(movie);
        }
        if (selMovie != null) {
            cboPhim.setSelectedItem(selMovie);
        }
        if (selFilterMovie != null) {
            cboLocPhim.setSelectedItem(selFilterMovie);
        }

        Object selRoom = cboPhong.getSelectedItem();
        Object selFilterRoom = cboLocPhong.getSelectedItem();
        cboPhong.removeAllItems();
        cboLocPhong.removeAllItems();
        cboLocPhong.addItem("Tất cả phòng");
        for (String room : rooms) {
            cboPhong.addItem(room);
            cboLocPhong.addItem(room);
        }
        if (selRoom != null) {
            cboPhong.setSelectedItem(selRoom);
        }
        if (selFilterRoom != null) {
            cboLocPhong.setSelectedItem(selFilterRoom);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlSearch = new javax.swing.JPanel();
        lblLocNgay = new javax.swing.JLabel();
        txtLocNgay = new javax.swing.JTextField();
        lblLocPhim = new javax.swing.JLabel();
        cboLocPhim = new javax.swing.JComboBox<>();
        lblLocPhong = new javax.swing.JLabel();
        cboLocPhong = new javax.swing.JComboBox<>();
        txtTimKiem = new javax.swing.JTextField();
        btnLoc = new javax.swing.JButton();
        btnTaiLai = new javax.swing.JButton();
        scrSuatChieu = new javax.swing.JScrollPane();
        tblSuatChieu = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        pnlFormTop = new javax.swing.JPanel();
        pnlLabels = new javax.swing.JPanel();
        lblMaSuat = new javax.swing.JLabel();
        lblPhim = new javax.swing.JLabel();
        lblPhong = new javax.swing.JLabel();
        lblNgayChieu = new javax.swing.JLabel();
        lblGioBatDau = new javax.swing.JLabel();
        lblGiaVe = new javax.swing.JLabel();
        lblTrangThai = new javax.swing.JLabel();
        pnlInputs = new javax.swing.JPanel();
        txtMaSuat = new javax.swing.JTextField();
        cboPhim = new javax.swing.JComboBox<>();
        cboPhong = new javax.swing.JComboBox<>();
        txtNgayChieu = new javax.swing.JTextField();
        txtGioBatDau = new javax.swing.JTextField();
        spnGiaVe = new javax.swing.JSpinner();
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

        lblLocNgay.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblLocNgay.setText("Ngày chiếu:");
        pnlSearch.add(lblLocNgay);

        txtLocNgay.setColumns(9);
        pnlSearch.add(txtLocNgay);

        lblLocPhim.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblLocPhim.setText("Chọn phim:");
        pnlSearch.add(lblLocPhim);

        cboLocPhim.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả phim" }));
        pnlSearch.add(cboLocPhim);

        lblLocPhong.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblLocPhong.setText("Phòng chiếu:");
        pnlSearch.add(lblLocPhong);

        cboLocPhong.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả phòng" }));
        pnlSearch.add(cboLocPhong);

        txtTimKiem.setColumns(12);
        txtTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLocActionPerformed(evt);
            }
        });
        pnlSearch.add(txtTimKiem);

        btnLoc.setBackground(new java.awt.Color(25, 124, 168));
        btnLoc.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnLoc.setForeground(new java.awt.Color(255, 255, 255));
        btnLoc.setText("Lọc");
        btnLoc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLocActionPerformed(evt);
            }
        });
        pnlSearch.add(btnLoc);

        btnTaiLai.setText("Tất cả");
        btnTaiLai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaiLaiActionPerformed(evt);
            }
        });
        pnlSearch.add(btnTaiLai);

        add(pnlSearch, java.awt.BorderLayout.PAGE_START);

        tblSuatChieu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã suất", "Tên phim", "Phòng chiếu", "Ngày chiếu", "Giờ bắt đầu", "Giá vé", "Trạng thái"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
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
        tblSuatChieu.setRowHeight(26);
        tblSuatChieu.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblSuatChieu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSuatChieuMouseClicked(evt);
            }
        });
        scrSuatChieu.setViewportView(tblSuatChieu);

        add(scrSuatChieu, java.awt.BorderLayout.CENTER);

        pnlForm.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder(null, "Thông tin suất chiếu mới", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 13)), javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10))); // NOI18N
        pnlForm.setPreferredSize(new java.awt.Dimension(310, 0));
        pnlForm.setLayout(new java.awt.BorderLayout(0, 14));

        pnlFormTop.setLayout(new java.awt.BorderLayout(10, 0));

        pnlLabels.setLayout(new java.awt.GridLayout(7, 1, 0, 10));

        lblMaSuat.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMaSuat.setText("Mã suất chiếu");
        pnlLabels.add(lblMaSuat);

        lblPhim.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPhim.setText("Phim");
        pnlLabels.add(lblPhim);

        lblPhong.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPhong.setText("Phòng chiếu");
        pnlLabels.add(lblPhong);

        lblNgayChieu.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNgayChieu.setText("Ngày chiếu");
        pnlLabels.add(lblNgayChieu);

        lblGioBatDau.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblGioBatDau.setText("Giờ bắt đầu");
        pnlLabels.add(lblGioBatDau);

        lblGiaVe.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblGiaVe.setText("Giá vé (VNĐ)");
        pnlLabels.add(lblGiaVe);

        lblTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTrangThai.setText("Trạng thái");
        pnlLabels.add(lblTrangThai);

        pnlFormTop.add(pnlLabels, java.awt.BorderLayout.LINE_START);

        pnlInputs.setLayout(new java.awt.GridLayout(7, 1, 0, 10));

        txtMaSuat.setEditable(false);
        pnlInputs.add(txtMaSuat);

        cboPhim.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Avatar: Dòng chảy của nước", "Đất Rừng Phương Nam", "Conan: Tàu Ngầm Sắt Màu Đen", "Oppenheimer" }));
        pnlInputs.add(cboPhim);

        cboPhong.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Phòng 01 (IMAX)", "Phòng 02 (Standard)", "Phòng 03 (Standard)", "Phòng 04 (3D VIP)" }));
        pnlInputs.add(cboPhong);

        txtNgayChieu.setText("14/12/2026");
        pnlInputs.add(txtNgayChieu);

        txtGioBatDau.setText("18:30");
        pnlInputs.add(txtGioBatDau);

        spnGiaVe.setModel(new javax.swing.SpinnerNumberModel(120000, 30000, 500000, 5000));
        pnlInputs.add(spnGiaVe);

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Sắp chiếu", "Đang chiếu", "Đã kết thúc" }));
        pnlInputs.add(cboTrangThai);

        pnlFormTop.add(pnlInputs, java.awt.BorderLayout.CENTER);

        pnlForm.add(pnlFormTop, java.awt.BorderLayout.PAGE_START);

        pnlButtons.setLayout(new java.awt.BorderLayout());

        pnlBtnGrid.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        btnThem.setBackground(new java.awt.Color(43, 124, 233));
        btnThem.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnThem.setForeground(new java.awt.Color(255, 255, 255));
        btnThem.setText("+ Thêm suất");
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
        btnXoa.setText("Hủy suất");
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

    private void btnLocActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLocActionPerformed
        List<RowFilter<Object, Object>> filters = new ArrayList<>();

        String ngay = txtLocNgay.getText().trim();
        if (!ngay.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(ngay), 3));
        }

        Object phim = cboLocPhim.getSelectedItem();
        if (phim != null && !"Tất cả phim".equals(phim.toString())) {
            filters.add(RowFilter.regexFilter("^" + Pattern.quote(phim.toString()) + "$", 1));
        }

        Object phong = cboLocPhong.getSelectedItem();
        if (phong != null && !"Tất cả phòng".equals(phong.toString())) {
            filters.add(RowFilter.regexFilter("^" + Pattern.quote(phong.toString()) + "$", 2));
        }

        String keyword = txtTimKiem.getText().trim();
        if (!keyword.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(keyword)));
        }

        rowSorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }//GEN-LAST:event_btnLocActionPerformed

    private void btnTaiLaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiLaiActionPerformed
        txtLocNgay.setText("");
        cboLocPhim.setSelectedIndex(0);
        cboLocPhong.setSelectedIndex(0);
        txtTimKiem.setText("");
        rowSorter.setRowFilter(null);
    }//GEN-LAST:event_btnTaiLaiActionPerformed

    private void tblSuatChieuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSuatChieuMouseClicked
        int viewRow = tblSuatChieu.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = tblSuatChieu.convertRowIndexToModel(viewRow);
        txtMaSuat.setText(String.valueOf(tableModel.getValueAt(modelRow, 0)));
        cboPhim.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 1)));
        cboPhong.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 2)));
        txtNgayChieu.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
        txtGioBatDau.setText(String.valueOf(tableModel.getValueAt(modelRow, 4)));
        spnGiaVe.setValue(parsePrice(String.valueOf(tableModel.getValueAt(modelRow, 5))));
        cboTrangThai.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 6)));
    }//GEN-LAST:event_tblSuatChieuMouseClicked

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        String ngay = txtNgayChieu.getText().trim();
        String gio = txtGioBatDau.getText().trim();
        if (ngay.isEmpty() || gio.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Ngày chiếu và Giờ bắt đầu!");
            return;
        }
        String maSuat = String.format("SC-%03d", nextId++);
        int giaVe = (Integer) spnGiaVe.getValue();
        tableModel.addRow(new Object[]{
            maSuat, cboPhim.getSelectedItem(), cboPhong.getSelectedItem(),
            ngay, gio, formatPrice(giaVe), cboTrangThai.getSelectedItem()
        });
        clearForm();
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        int viewRow = tblSuatChieu.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 suất chiếu trong bảng để cập nhật!");
            return;
        }
        int modelRow = tblSuatChieu.convertRowIndexToModel(viewRow);
        int giaVe = (Integer) spnGiaVe.getValue();
        tableModel.setValueAt(cboPhim.getSelectedItem(), modelRow, 1);
        tableModel.setValueAt(cboPhong.getSelectedItem(), modelRow, 2);
        tableModel.setValueAt(txtNgayChieu.getText().trim(), modelRow, 3);
        tableModel.setValueAt(txtGioBatDau.getText().trim(), modelRow, 4);
        tableModel.setValueAt(formatPrice(giaVe), modelRow, 5);
        tableModel.setValueAt(cboTrangThai.getSelectedItem(), modelRow, 6);
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        int viewRow = tblSuatChieu.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 suất chiếu trong bảng để hủy!");
            return;
        }
        int modelRow = tblSuatChieu.convertRowIndexToModel(viewRow);
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận hủy suất chiếu đang chọn?", "Hủy suất chiếu", JOptionPane.YES_NO_OPTION);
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
            javax.swing.JFrame frame = new javax.swing.JFrame("Quản lý Suất chiếu");
            frame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
            frame.add(new ShowtimeManagementPanel());
            frame.setSize(1050, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnLoc;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnTaiLai;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboLocPhim;
    private javax.swing.JComboBox<String> cboLocPhong;
    private javax.swing.JComboBox<String> cboPhim;
    private javax.swing.JComboBox<String> cboPhong;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JLabel lblGiaVe;
    private javax.swing.JLabel lblGioBatDau;
    private javax.swing.JLabel lblLocNgay;
    private javax.swing.JLabel lblLocPhim;
    private javax.swing.JLabel lblLocPhong;
    private javax.swing.JLabel lblMaSuat;
    private javax.swing.JLabel lblNgayChieu;
    private javax.swing.JLabel lblPhim;
    private javax.swing.JLabel lblPhong;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JPanel pnlBtnGrid;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlFormTop;
    private javax.swing.JPanel pnlInputs;
    private javax.swing.JPanel pnlLabels;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JScrollPane scrSuatChieu;
    private javax.swing.JSpinner spnGiaVe;
    private javax.swing.JTable tblSuatChieu;
    private javax.swing.JTextField txtGioBatDau;
    private javax.swing.JTextField txtLocNgay;
    private javax.swing.JTextField txtMaSuat;
    private javax.swing.JTextField txtNgayChieu;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
