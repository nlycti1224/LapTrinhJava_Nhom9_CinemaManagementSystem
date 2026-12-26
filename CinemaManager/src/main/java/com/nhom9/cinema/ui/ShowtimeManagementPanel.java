package com.nhom9.cinema.ui;

import com.nhom9.cinema.dao.MovieDAO;
import com.nhom9.cinema.dao.RoomDAO;
import com.nhom9.cinema.dao.ShowtimeDAO;
import com.nhom9.cinema.model.Movie;
import com.nhom9.cinema.model.Room;
import com.nhom9.cinema.model.Showtime;
import com.nhom9.cinema.util.ThemeConfig;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 * Màn hình Quản lý Suất chiếu (hỗ trợ kéo thả trong tab Design của NetBeans).
 */
public class ShowtimeManagementPanel extends javax.swing.JPanel {

    private static final NumberFormat CURRENCY_FMT = NumberFormat.getInstance(new Locale("vi", "VN"));
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    private final ShowtimeDAO showtimeDAO = new ShowtimeDAO();
    private final MovieDAO movieDAO = new MovieDAO();
    private final RoomDAO roomDAO = new RoomDAO();

    private List<Movie> movieList = new ArrayList<>();
    private List<Room> roomList = new ArrayList<>();

    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;

    public ShowtimeManagementPanel() {
        initComponents();
        spnGiaVe.setModel(new SpinnerNumberModel(120000, 0, 99999999, 5000));
        cboTrangThai.setEnabled(false);
        cboTrangThai.setToolTipText("Trạng thái tự động tính theo ngày giờ chiếu");
        txtLocNgay.putClientProperty("JTextField.placeholderText", "dd/MM/yyyy");
        txtNgayChieu.putClientProperty("JTextField.placeholderText", "dd/MM/yyyy");
        txtGioBatDau.putClientProperty("JTextField.placeholderText", "HH:mm");
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tìm phim / phòng...");
        tableModel = (DefaultTableModel) tblSuatChieu.getModel();
        rowSorter = new TableRowSorter<>(tableModel);
        rowSorter.setComparator(0, Comparator.comparingInt(o -> {
            try {
                return Integer.parseInt(String.valueOf(o).trim());
            } catch (NumberFormatException ex) {
                return Integer.MAX_VALUE;
            }
        }));
        tblSuatChieu.setRowSorter(rowSorter);
        txtNgayChieu.setText(LocalDate.now().format(DATE_FMT));
        reloadData();
    }

    public void reloadData() {
        loadDropdownData();
        loadShowtimes(null, null, null, null);
    }

    private void loadDropdownData() {
        try {
            Object selMovie = cboPhim.getSelectedItem();
            Object selFilterMovie = cboLocPhim.getSelectedItem();
            Object selRoom = cboPhong.getSelectedItem();
            Object selFilterRoom = cboLocPhong.getSelectedItem();

            movieList = movieDAO.getAll();
            roomList = roomDAO.getAll();

            List<String> movieTitles = new ArrayList<>();
            for (Movie movie : movieList) {
                movieTitles.add(movie.getTitle());
            }
            List<String> roomNames = new ArrayList<>();
            for (Room room : roomList) {
                roomNames.add(room.getRoomName());
            }
            refreshDropdowns(movieTitles, roomNames);

            if (selMovie != null) {
                cboPhim.setSelectedItem(selMovie);
            }
            if (selFilterMovie != null) {
                cboLocPhim.setSelectedItem(selFilterMovie);
            }
            if (selRoom != null) {
                cboPhong.setSelectedItem(selRoom);
            }
            if (selFilterRoom != null) {
                cboLocPhong.setSelectedItem(selFilterRoom);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể tải danh sách phim/phòng từ SQL Server:\n" + ex.getMessage(),
                    "Lỗi cơ sở dữ liệu",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadShowtimes(LocalDate date, Integer movieId, Integer roomId, String keyword) {
        try {
            boolean hasFilter = date != null || movieId != null || roomId != null
                    || (keyword != null && !keyword.trim().isEmpty());
            List<Showtime> list = hasFilter
                    ? showtimeDAO.search(date, movieId, roomId, keyword)
                    : showtimeDAO.getAll();

            rowSorter.setRowFilter(null);
            tableModel.setRowCount(0);
            for (Showtime s : list) {
                LocalDateTime st = s.getStartTime();
                String dateStr = st == null ? "" : st.toLocalDate().format(DATE_FMT);
                String timeStr = st == null ? "" : st.toLocalTime().format(TIME_FMT);
                String status = computeStatus(st, s.getMovieDurationMin());
                tableModel.addRow(new Object[]{
                    String.valueOf(s.getShowtimeId()),
                    s.getMovieTitle() == null ? "" : s.getMovieTitle(),
                    s.getRoomName() == null ? "" : s.getRoomName(),
                    dateStr,
                    timeStr,
                    formatPrice(s.getTicketPrice()),
                    status
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể tải danh sách suất chiếu từ SQL Server:\n" + ex.getMessage(),
                    "Lỗi cơ sở dữ liệu",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String computeStatus(LocalDateTime startTime, int durationMin) {
        if (startTime == null) {
            return "Sắp chiếu";
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusMinutes(Math.max(0, durationMin));
        if (now.isBefore(startTime)) {
            return "Sắp chiếu";
        }
        if (now.isAfter(endTime)) {
            return "Đã kết thúc";
        }
        return "Đang chiếu";
    }

    private String formatPrice(BigDecimal price) {
        if (price == null) {
            return "0đ";
        }
        return CURRENCY_FMT.format(price.longValue()) + "đ";
    }

    private int parsePrice(String formatted) {
        String digits = formatted.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? 120000 : Integer.parseInt(digits);
    }

    public static LocalDateTime parseStartDateTime(String dateStr, String timeStr) {
        String d = dateStr == null ? "" : dateStr.trim();
        String t = timeStr == null ? "" : timeStr.trim();
        if (d.isEmpty() || t.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập Ngày chiếu (dd/MM/yyyy) và Giờ bắt đầu (HH:mm)!");
        }
        LocalDate date;
        try {
            date = LocalDate.parse(d, DATE_FMT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Ngày chiếu không hợp lệ! Dùng định dạng dd/MM/yyyy (VD: 25/12/2026).");
        }
        LocalTime time;
        try {
            time = LocalTime.parse(t, TIME_FMT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Giờ bắt đầu không hợp lệ! Dùng định dạng HH:mm (00:00 - 23:59, VD: 18:30).");
        }
        return LocalDateTime.of(date, time);
    }

    public static BigDecimal parseTicketPrice(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập Giá vé (VNĐ)!");
        }
        String cleaned = raw.trim()
                .replaceAll("(?i)\\s*(vnđ|vnd|đ)$", "")
                .replaceAll("\\s+", "");
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập Giá vé (VNĐ)!");
        }
        if (cleaned.startsWith("-")) {
            throw new IllegalArgumentException("Giá vé không được âm (phải lớn hơn 0)!");
        }
        if (!cleaned.matches("^[0-9]+$") && !cleaned.matches("^[0-9]{1,3}([.,][0-9]{3})+$")) {
            throw new IllegalArgumentException("Giá vé không hợp lệ! Vui lòng nhập số nguyên dương (VD: 120000).");
        }
        String digits = cleaned.replace(".", "").replace(",", "");
        BigDecimal value = new BigDecimal(digits);
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Giá vé phải lớn hơn 0!");
        }
        if (value.compareTo(MAX_PRICE) > 0) {
            throw new IllegalArgumentException("Giá vé vượt quá giới hạn cho phép!");
        }
        return value;
    }

    private String getSpinnerText(JSpinner spinner) {
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
            return editor.getTextField().getText();
        }
        return String.valueOf(spinner.getValue());
    }

    private void refreshCurrentView() {
        String ngay = txtLocNgay.getText().trim();
        LocalDate date = null;
        if (!ngay.isEmpty()) {
            try {
                date = LocalDate.parse(ngay, DATE_FMT);
            } catch (DateTimeParseException ex) {
                reloadData();
                return;
            }
        }
        int movieFilterIdx = cboLocPhim.getSelectedIndex();
        Integer movieId = (movieFilterIdx > 0 && movieFilterIdx - 1 < movieList.size())
                ? movieList.get(movieFilterIdx - 1).getMovieId()
                : null;
        int roomFilterIdx = cboLocPhong.getSelectedIndex();
        Integer roomId = (roomFilterIdx > 0 && roomFilterIdx - 1 < roomList.size())
                ? roomList.get(roomFilterIdx - 1).getRoomId()
                : null;
        loadShowtimes(date, movieId, roomId, txtTimKiem.getText().trim());
    }

    private void clearForm() {
        txtMaSuat.setText("");
        if (cboPhim.getItemCount() > 0) {
            cboPhim.setSelectedIndex(0);
        }
        if (cboPhong.getItemCount() > 0) {
            cboPhong.setSelectedIndex(0);
        }
        txtNgayChieu.setText(LocalDate.now().format(DATE_FMT));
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
        LocalDate date = null;
        String ngay = txtLocNgay.getText().trim();
        if (!ngay.isEmpty()) {
            try {
                date = LocalDate.parse(ngay, DATE_FMT);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Ngày lọc không hợp lệ! Vui lòng nhập theo định dạng dd/MM/yyyy.",
                        "Dữ liệu không hợp lệ",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

        int movieFilterIdx = cboLocPhim.getSelectedIndex();
        Integer movieId = (movieFilterIdx > 0 && movieFilterIdx - 1 < movieList.size())
                ? movieList.get(movieFilterIdx - 1).getMovieId()
                : null;

        int roomFilterIdx = cboLocPhong.getSelectedIndex();
        Integer roomId = (roomFilterIdx > 0 && roomFilterIdx - 1 < roomList.size())
                ? roomList.get(roomFilterIdx - 1).getRoomId()
                : null;

        String keyword = txtTimKiem.getText().trim();
        loadShowtimes(date, movieId, roomId, keyword);
    }//GEN-LAST:event_btnLocActionPerformed

    private void btnTaiLaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiLaiActionPerformed
        txtLocNgay.setText("");
        if (cboLocPhim.getItemCount() > 0) {
            cboLocPhim.setSelectedIndex(0);
        }
        if (cboLocPhong.getItemCount() > 0) {
            cboLocPhong.setSelectedIndex(0);
        }
        txtTimKiem.setText("");
        reloadData();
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
        int price = Math.max(0, Math.min(99999999, parsePrice(String.valueOf(tableModel.getValueAt(modelRow, 5)))));
        spnGiaVe.setValue(price);
        cboTrangThai.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 6)));
    }//GEN-LAST:event_tblSuatChieuMouseClicked

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        int movieIdx = cboPhim.getSelectedIndex();
        int roomIdx = cboPhong.getSelectedIndex();
        if (movieIdx < 0 || movieIdx >= movieList.size() || roomIdx < 0 || roomIdx >= roomList.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Phim và Phòng chiếu!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            LocalDateTime startTime = parseStartDateTime(
                    txtNgayChieu.getText(),
                    txtGioBatDau.getText()
            );
            int movieId = movieList.get(movieIdx).getMovieId();
            int roomId = roomList.get(roomIdx).getRoomId();
            BigDecimal giaVe = parseTicketPrice(getSpinnerText(spnGiaVe));
            spnGiaVe.setValue(giaVe.intValue());

            Showtime showtime = new Showtime(0, movieId, roomId, startTime, giaVe);
            showtimeDAO.insert(showtime);
            refreshCurrentView();
            clearForm();
            JOptionPane.showMessageDialog(this, "Đã thêm suất chiếu thành công (ID: " + showtime.getShowtimeId() + ")!");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể thêm suất chiếu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Thêm suất chiếu thất bại:\n" + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        String idText = txtMaSuat.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 suất chiếu trong bảng để cập nhật!", "Chưa chọn suất chiếu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int movieIdx = cboPhim.getSelectedIndex();
        int roomIdx = cboPhong.getSelectedIndex();
        if (movieIdx < 0 || movieIdx >= movieList.size() || roomIdx < 0 || roomIdx >= roomList.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Phim và Phòng chiếu!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int showtimeId = Integer.parseInt(idText);
            LocalDateTime startTime = parseStartDateTime(
                    txtNgayChieu.getText(),
                    txtGioBatDau.getText()
            );
            int movieId = movieList.get(movieIdx).getMovieId();
            int roomId = roomList.get(roomIdx).getRoomId();
            BigDecimal giaVe = parseTicketPrice(getSpinnerText(spnGiaVe));
            spnGiaVe.setValue(giaVe.intValue());

            Showtime showtime = new Showtime(showtimeId, movieId, roomId, startTime, giaVe);
            if (showtimeDAO.update(showtime)) {
                refreshCurrentView();
                JOptionPane.showMessageDialog(this, "Cập nhật suất chiếu thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy suất chiếu để cập nhật!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể cập nhật suất chiếu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cập nhật suất chiếu thất bại:\n" + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        String idText = txtMaSuat.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 suất chiếu trong bảng để hủy!", "Chưa chọn suất chiếu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận hủy suất chiếu đang chọn?", "Hủy suất chiếu", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int showtimeId = Integer.parseInt(idText);
            if (showtimeDAO.delete(showtimeId)) {
                refreshCurrentView();
                clearForm();
                JOptionPane.showMessageDialog(this, "Đã hủy suất chiếu thành công!");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy suất chiếu để hủy!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể hủy suất chiếu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Hủy suất chiếu thất bại:\n" + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        clearForm();
    }//GEN-LAST:event_btnLamMoiActionPerformed

    public static void main(String[] args) {
        ThemeConfig.apply();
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
