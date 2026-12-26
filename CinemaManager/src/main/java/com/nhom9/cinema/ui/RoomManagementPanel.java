package com.nhom9.cinema.ui;

import com.nhom9.cinema.dao.RoomDAO;
import com.nhom9.cinema.model.Room;
import com.nhom9.cinema.util.ThemeConfig;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Màn hình Quản lý Phòng chiếu (hỗ trợ kéo thả trong tab Design của NetBeans).
 */
public class RoomManagementPanel extends javax.swing.JPanel {

    private final RoomDAO roomDAO = new RoomDAO();
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;

    public RoomManagementPanel() {
        initComponents();
        txtTenPhong.putClientProperty("JTextField.placeholderText", "VD: Phòng chiếu 3");
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tìm theo mã, tên, số ghế...");
        tableModel = (DefaultTableModel) tblPhong.getModel();
        rowSorter = new TableRowSorter<>(tableModel);
        rowSorter.setComparator(0, Comparator.comparingInt(o -> {
            try {
                return Integer.parseInt(String.valueOf(o).trim());
            } catch (NumberFormatException ex) {
                return Integer.MAX_VALUE;
            }
        }));
        tblPhong.setRowSorter(rowSorter);
        reloadData();
    }

    public void reloadData() {
        loadRooms(null);
    }

    private void loadRooms(String keyword) {
        try {
            List<Room> rooms = (keyword == null || keyword.trim().isEmpty())
                    ? roomDAO.getAll()
                    : roomDAO.search(keyword);
            rowSorter.setRowFilter(null);
            tableModel.setRowCount(0);
            for (Room room : rooms) {
                int[] dims = deriveDimensions(room.getTotalSeats());
                tableModel.addRow(new Object[]{
                    String.valueOf(room.getRoomId()),
                    room.getRoomName(),
                    "Standard",
                    dims[0],
                    dims[1],
                    room.getTotalSeats(),
                    "Hoạt động"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể tải danh sách phòng chiếu từ SQL Server:\n" + ex.getMessage(),
                    "Lỗi cơ sở dữ liệu",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private int[] deriveDimensions(int totalSeats) {
        if (totalSeats <= 0) {
            return new int[]{8, 10};
        }
        int bestRows = -1;
        int bestCols = -1;
        int sqrt = (int) Math.sqrt(totalSeats);
        for (int r = sqrt; r >= 3; r--) {
            if (totalSeats % r == 0) {
                int c = totalSeats / r;
                if (r <= 20 && c >= 4 && c <= 25) {
                    bestRows = r;
                    bestCols = c;
                    break;
                }
            }
        }
        if (bestRows == -1) {
            int cols = 10;
            int rows = Math.max(3, Math.min(20, (int) Math.ceil(totalSeats / (double) cols)));
            return new int[]{rows, cols};
        }
        return new int[]{bestRows, bestCols};
    }

    public static int parseSeatDimension(String raw, String fieldName, int min, int max) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập " + fieldName + "!");
        }
        int value;
        try {
            value = Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " phải là số nguyên hợp lệ!");
        }
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " phải lớn hơn 0 (không được âm hoặc bằng 0)!");
        }
        if (value < min || value > max) {
            throw new IllegalArgumentException(fieldName + " phải nằm trong khoảng " + min + " đến " + max + "!");
        }
        return value;
    }

    private String getSpinnerText(JSpinner spinner) {
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
            return editor.getTextField().getText();
        }
        return String.valueOf(spinner.getValue());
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
        loadRooms(txtTimKiem.getText().trim());
    }//GEN-LAST:event_btnTimKiemActionPerformed

    private void btnTaiLaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiLaiActionPerformed
        txtTimKiem.setText("");
        loadRooms(null);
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
        int rows = Math.max(3, Math.min(20, Integer.parseInt(String.valueOf(tableModel.getValueAt(modelRow, 3)))));
        int cols = Math.max(4, Math.min(25, Integer.parseInt(String.valueOf(tableModel.getValueAt(modelRow, 4)))));
        spnSoHang.setValue(rows);
        spnSoCot.setValue(cols);
        updateTotalSeats();
        cboTrangThai.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 6)));
    }//GEN-LAST:event_tblPhongMouseClicked

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        String tenPhong = txtTenPhong.getText().trim();
        if (tenPhong.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Tên phòng chiếu!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int rows = parseSeatDimension(getSpinnerText(spnSoHang), "Số hàng ghế", 1, 20);
            int cols = parseSeatDimension(getSpinnerText(spnSoCot), "Số ghế/hàng", 1, 25);
            spnSoHang.setValue(Math.max(3, rows));
            spnSoCot.setValue(Math.max(4, cols));
            Room room = new Room(0, tenPhong, rows * cols);
            roomDAO.insertWithSeats(room, rows, cols);
            loadRooms(txtTimKiem.getText().trim());
            clearForm();
            JOptionPane.showMessageDialog(
                    this,
                    "Đã thêm phòng chiếu (ID: " + room.getRoomId() + ") và tự động tạo " + (rows * cols) + " ghế!"
            );
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể thêm phòng", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Thêm phòng thất bại:\n" + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        String idText = txtMaPhong.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 phòng trong bảng để cập nhật!", "Chưa chọn phòng", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String tenPhong = txtTenPhong.getText().trim();
        if (tenPhong.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên phòng chiếu không được để trống!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int roomId = Integer.parseInt(idText);
            int rows = parseSeatDimension(getSpinnerText(spnSoHang), "Số hàng ghế", 1, 20);
            int cols = parseSeatDimension(getSpinnerText(spnSoCot), "Số ghế/hàng", 1, 25);
            Room room = new Room(roomId, tenPhong, rows * cols);
            if (roomDAO.updateWithSeats(room, rows, cols)) {
                loadRooms(txtTimKiem.getText().trim());
                JOptionPane.showMessageDialog(this, "Cập nhật phòng chiếu thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phòng để cập nhật!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể cập nhật phòng", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cập nhật phòng thất bại:\n" + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        String idText = txtMaPhong.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 phòng trong bảng để xóa!", "Chưa chọn phòng", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận xóa phòng đang chọn (và toàn bộ ghế của phòng)?", "Xóa phòng", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int roomId = Integer.parseInt(idText);
            if (roomDAO.delete(roomId)) {
                loadRooms(txtTimKiem.getText().trim());
                clearForm();
                JOptionPane.showMessageDialog(this, "Đã xóa phòng chiếu thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phòng để xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Xóa phòng thất bại:\n" + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        clearForm();
    }//GEN-LAST:event_btnLamMoiActionPerformed

    public static void main(String[] args) {
        ThemeConfig.apply();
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
