package com.nhom9.cinema.ui;

import com.nhom9.cinema.dao.MovieDAO;
import com.nhom9.cinema.model.Movie;
import com.nhom9.cinema.util.ThemeConfig;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Màn hình Quản lý Phim (hỗ trợ kéo thả trong tab Design của NetBeans).
 */
public class MovieManagementPanel extends javax.swing.JPanel {

    private static final NumberFormat CURRENCY_FMT = NumberFormat.getInstance(new Locale("vi", "VN"));
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999");

    private final MovieDAO movieDAO = new MovieDAO();
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;

    public MovieManagementPanel() {
        initComponents();
        lblDaoDien.setText("Giá cơ bản");
        tblPhim.getColumnModel().getColumn(4).setHeaderValue("Giá cơ bản (VNĐ)");
        tblPhim.getTableHeader().repaint();
        cboTheLoai.setEditable(true);
        txtDaoDien.setText("80000");
        txtTenPhim.putClientProperty("JTextField.placeholderText", "Nhập tên phim...");
        txtDaoDien.putClientProperty("JTextField.placeholderText", "VD: 80000");
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tìm theo mã, tên, thể loại...");
        tableModel = (DefaultTableModel) tblPhim.getModel();
        rowSorter = new TableRowSorter<>(tableModel);
        rowSorter.setComparator(0, Comparator.comparingInt(o -> {
            try {
                return Integer.parseInt(String.valueOf(o).trim());
            } catch (NumberFormatException ex) {
                return Integer.MAX_VALUE;
            }
        }));
        tblPhim.setRowSorter(rowSorter);
        reloadData();
    }

    public void reloadData() {
        loadMovies(null);
    }

    private void loadMovies(String keyword) {
        try {
            List<Movie> movies = (keyword == null || keyword.trim().isEmpty())
                    ? movieDAO.getAll()
                    : movieDAO.search(keyword);
            rowSorter.setRowFilter(null);
            tableModel.setRowCount(0);
            for (Movie movie : movies) {
                tableModel.addRow(new Object[]{
                    String.valueOf(movie.getMovieId()),
                    movie.getTitle(),
                    movie.getGenre() == null ? "" : movie.getGenre(),
                    movie.getDurationMin(),
                    formatPrice(movie.getBasePrice()),
                    movie.getStatus()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể tải danh sách phim từ SQL Server:\n" + ex.getMessage(),
                    "Lỗi cơ sở dữ liệu",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String formatPrice(BigDecimal price) {
        if (price == null) {
            return "0đ";
        }
        return CURRENCY_FMT.format(price.longValue()) + "đ";
    }

    public static BigDecimal parseBasePrice(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập Giá cơ bản (VNĐ)!");
        }
        String cleaned = raw.trim()
                .replaceAll("(?i)\\s*(vnđ|vnd|đ)$", "")
                .replaceAll("\\s+", "");
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập Giá cơ bản (VNĐ)!");
        }
        if (cleaned.startsWith("-")) {
            throw new IllegalArgumentException("Giá cơ bản không được âm (phải lớn hơn 0)!");
        }
        if (!cleaned.matches("^[0-9]+$") && !cleaned.matches("^[0-9]{1,3}([.,][0-9]{3})+$")) {
            throw new IllegalArgumentException("Giá cơ bản không hợp lệ! Vui lòng chỉ nhập số nguyên dương (VD: 80000).");
        }
        String digits = cleaned.replace(".", "").replace(",", "");
        BigDecimal value = new BigDecimal(digits);
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Giá cơ bản phải lớn hơn 0!");
        }
        if (value.compareTo(MAX_PRICE) > 0) {
            throw new IllegalArgumentException("Giá cơ bản vượt quá giới hạn cho phép!");
        }
        return value;
    }

    public static int parseDuration(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập Thời lượng phim!");
        }
        String cleaned = raw.trim();
        int value;
        try {
            value = Integer.parseInt(cleaned);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Thời lượng phim phải là số nguyên hợp lệ!");
        }
        if (value <= 0) {
            throw new IllegalArgumentException("Thời lượng phim phải lớn hơn 0 phút (không được âm hoặc bằng 0)!");
        }
        if (value > 600) {
            throw new IllegalArgumentException("Thời lượng phim tối đa 600 phút!");
        }
        return value;
    }

    private String getSpinnerText(JSpinner spinner) {
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
            return editor.getTextField().getText();
        }
        return String.valueOf(spinner.getValue());
    }

    private String getSelectedGenre() {
        Object item = cboTheLoai.isEditable()
                ? cboTheLoai.getEditor().getItem()
                : cboTheLoai.getSelectedItem();
        String genre = item == null ? "" : item.toString().trim();
        if (genre.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn hoặc nhập Thể loại phim!");
        }
        return genre;
    }

    private void clearForm() {
        txtMaPhim.setText("");
        txtTenPhim.setText("");
        cboTheLoai.setSelectedIndex(0);
        spnThoiLuong.setValue(120);
        txtDaoDien.setText("80000");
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
        loadMovies(txtTimKiem.getText().trim());
    }//GEN-LAST:event_btnTimKiemActionPerformed

    private void btnTaiLaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiLaiActionPerformed
        txtTimKiem.setText("");
        loadMovies(null);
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
        String priceDigits = String.valueOf(tableModel.getValueAt(modelRow, 4)).replaceAll("[^0-9]", "");
        txtDaoDien.setText(priceDigits.isEmpty() ? "80000" : priceDigits);
        cboTrangThai.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 5)));
    }//GEN-LAST:event_tblPhimMouseClicked

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        String tenPhim = txtTenPhim.getText().trim();
        if (tenPhim.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Tên phim!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String theLoai = getSelectedGenre();
            int thoiLuong = parseDuration(getSpinnerText(spnThoiLuong));
            spnThoiLuong.setValue(thoiLuong);
            BigDecimal giaCoBan = parseBasePrice(txtDaoDien.getText());
            String trangThai = String.valueOf(cboTrangThai.getSelectedItem());

            Movie movie = new Movie(0, tenPhim, theLoai, thoiLuong, giaCoBan, trangThai);
            movieDAO.insert(movie);
            loadMovies(txtTimKiem.getText().trim());
            clearForm();
            JOptionPane.showMessageDialog(this, "Đã thêm phim mới thành công (ID: " + movie.getMovieId() + ")!");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Thêm phim thất bại:\n" + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        String idText = txtMaPhim.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 phim trong bảng để cập nhật!", "Chưa chọn phim", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String tenPhim = txtTenPhim.getText().trim();
        if (tenPhim.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên phim không được để trống!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int movieId = Integer.parseInt(idText);
            String theLoai = getSelectedGenre();
            int thoiLuong = parseDuration(getSpinnerText(spnThoiLuong));
            spnThoiLuong.setValue(thoiLuong);
            BigDecimal giaCoBan = parseBasePrice(txtDaoDien.getText());
            String trangThai = String.valueOf(cboTrangThai.getSelectedItem());

            Movie movie = new Movie(movieId, tenPhim, theLoai, thoiLuong, giaCoBan, trangThai);
            if (movieDAO.update(movie)) {
                loadMovies(txtTimKiem.getText().trim());
                JOptionPane.showMessageDialog(this, "Cập nhật phim thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phim để cập nhật!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cập nhật phim thất bại:\n" + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        String idText = txtMaPhim.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 phim trong bảng để xóa!", "Chưa chọn phim", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận xóa phim đang chọn?", "Xóa phim", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int movieId = Integer.parseInt(idText);
            if (movieDAO.delete(movieId)) {
                loadMovies(txtTimKiem.getText().trim());
                clearForm();
                JOptionPane.showMessageDialog(this, "Đã xóa phim thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phim để xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Xóa phim thất bại:\n" + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        clearForm();
    }//GEN-LAST:event_btnLamMoiActionPerformed

    public static void main(String[] args) {
        ThemeConfig.apply();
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
