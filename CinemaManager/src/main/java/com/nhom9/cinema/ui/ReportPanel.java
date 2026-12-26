package com.nhom9.cinema.ui;

import com.nhom9.cinema.dao.ReportDAO;
import com.nhom9.cinema.dao.ReportDAO.MovieRevenueRow;
import com.nhom9.cinema.util.ThemeConfig;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;

/**
 * Màn hình Thống kê Doanh thu (Quest JV-05 / JV-10).
 * Hiển thị thanh lọc theo khoảng ngày, 3 thẻ KPI Card nổi bật
 * và bảng JTable thống kê doanh thu theo từng phim từ SQL Server (CinemaDB).
 */
public class ReportPanel extends JPanel {

    // Bảng màu đồng bộ với MainFrame
    private static final Color BG_MAIN = new Color(0xF8, 0xFA, 0xFC);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(0xE2, 0xE8, 0xF0);
    private static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A);
    private static final Color TEXT_SECONDARY = new Color(0x47, 0x55, 0x69);

    private static final Color ACCENT_BLUE = new Color(0x25, 0x63, 0xEB);
    private static final Color ACCENT_GREEN = new Color(0x16, 0xA3, 0x4A);
    private static final Color ACCENT_AMBER = new Color(0xD9, 0x77, 0x06);
    private static final Color TABLE_HEADER_BG = new Color(0xF1, 0xF5, 0xF9);
    private static final Color TABLE_SELECTION_BG = new Color(0xDB, 0xEA, 0xFE);

    private static final DecimalFormat CURRENCY_FMT;
    private static final DateTimeFormatter STRICT_DATE_FMT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("vi", "VN"));
        symbols.setGroupingSeparator('.');
        CURRENCY_FMT = new DecimalFormat("#,###", symbols);
    }

    private JTextField txtFromDate;
    private JTextField txtToDate;
    private JButton btnFilter;
    private JButton btnExport;

    private JLabel lblTotalRevenueValue;
    private JLabel lblTotalTicketsValue;
    private JLabel lblTopMovieValue;
    private JLabel lblTopMovieSub;
    private JLabel lblPeriodNote;

    private JTable reportTable;
    private DefaultTableModel tableModel;

    private final ReportDAO reportDAO = new ReportDAO();

    public ReportPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(BG_MAIN);
        setBorder(new EmptyBorder(4, 4, 4, 4));

        JPanel topArea = new JPanel();
        topArea.setLayout(new BoxLayout(topArea, BoxLayout.Y_AXIS));
        topArea.setOpaque(false);
        topArea.add(createFilterBar());
        topArea.add(Box.createVerticalStrut(14));
        topArea.add(createKpiSection());

        add(topArea, BorderLayout.NORTH);
        add(createTableSection(), BorderLayout.CENTER);

        reloadData();
        bindEvents();
    }

    /**
     * Tải lại khoảng ngày có dữ liệu vé thực tế từ SQL Server và cập nhật bảng thống kê.
     */
    public void reloadData() {
        LocalDate fromDate;
        LocalDate toDate;
        try {
            LocalDate[] range = reportDAO.getBookedDateRange();
            if (range != null) {
                fromDate = range[0];
                toDate = range[1];
            } else {
                LocalDate now = LocalDate.now();
                fromDate = now.withDayOfMonth(1);
                toDate = now;
            }
            txtFromDate.setText(fromDate.toString());
            txtToDate.setText(toDate.toString());
            applyStatistics(fromDate, toDate);
        } catch (Exception ex) {
            lblTotalRevenueValue.setText("0 đ");
            lblTotalTicketsValue.setText("0 vé");
            lblTopMovieValue.setText("Lỗi SQL");
            lblTopMovieValue.setToolTipText(ex.getMessage());
            lblTopMovieSub.setText("Không thể kết nối CSDL");
            lblPeriodNote.setText("Lỗi tải dữ liệu SQL Server");
        }
    }

    /**
     * Thanh lọc trên cùng gồm Từ ngày (yyyy-MM-dd), Đến ngày (yyyy-MM-dd), nút Thống kê và Xuất báo cáo.
     */
    private JPanel createFilterBar() {
        JPanel filterCard = createCardPanel(new BorderLayout(16, 8));

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftControls.setOpaque(false);

        JLabel lblFrom = new JLabel("Từ ngày:");
        lblFrom.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFrom.setForeground(TEXT_PRIMARY);

        txtFromDate = createDateField("2026-12-01");

        JLabel lblTo = new JLabel("Đến ngày:");
        lblTo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTo.setForeground(TEXT_PRIMARY);

        txtToDate = createDateField("2026-12-31");

        JLabel lblHint = new JLabel("(yyyy-MM-dd)");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHint.setForeground(TEXT_SECONDARY);

        leftControls.add(lblFrom);
        leftControls.add(txtFromDate);
        leftControls.add(lblTo);
        leftControls.add(txtToDate);
        leftControls.add(lblHint);

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightButtons.setOpaque(false);

        btnFilter = createActionButton("Thống kê", ACCENT_BLUE);
        btnExport = createActionButton("Xuất báo cáo", ACCENT_GREEN);

        rightButtons.add(btnFilter);
        rightButtons.add(btnExport);

        filterCard.add(leftControls, BorderLayout.WEST);
        filterCard.add(rightButtons, BorderLayout.EAST);

        return filterCard;
    }

    /**
     * Khu vực 3 thẻ KPI Card nằm ngang đều 3 cột.
     */
    private JPanel createKpiSection() {
        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiGrid.setOpaque(false);

        lblTotalRevenueValue = new JLabel("0 đ");
        lblTotalTicketsValue = new JLabel("0 vé");
        lblTopMovieValue = new JLabel("---");
        lblTopMovieSub = new JLabel("Theo tổng doanh thu trong kỳ");

        kpiGrid.add(createKpiCard(
                "TỔNG DOANH THU",
                lblTotalRevenueValue,
                new JLabel("Doanh thu bán vé toàn rạp"),
                ACCENT_BLUE
        ));

        kpiGrid.add(createKpiCard(
                "TỔNG SỐ VÉ ĐÃ BÁN",
                lblTotalTicketsValue,
                new JLabel("Số lượng vé thanh toán thành công"),
                ACCENT_GREEN
        ));

        kpiGrid.add(createKpiCard(
                "PHIM ĂN KHÁCH NHẤT",
                lblTopMovieValue,
                lblTopMovieSub,
                ACCENT_AMBER
        ));

        return kpiGrid;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, JLabel subLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                        new EmptyBorder(16, 16, 16, 16)
                )
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(TEXT_SECONDARY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(TEXT_PRIMARY);

        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(TEXT_SECONDARY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subLabel, BorderLayout.SOUTH);

        return card;
    }

    /**
     * Bảng thống kê doanh thu theo từng phim.
     */
    private JPanel createTableSection() {
        JPanel tableCard = createCardPanel(new BorderLayout(0, 12));

        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setOpaque(false);

        JLabel lblTitle = new JLabel("Chi tiết Doanh thu theo Phim");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(TEXT_PRIMARY);

        lblPeriodNote = new JLabel("Kỳ báo cáo: 2026-12-01 đến 2026-12-31");
        lblPeriodNote.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPeriodNote.setForeground(TEXT_SECONDARY);

        headerBar.add(lblTitle, BorderLayout.WEST);
        headerBar.add(lblPeriodNote, BorderLayout.EAST);

        String[] columns = {"Tên phim", "Số suất chiếu", "Số vé bán", "Doanh thu"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportTable = new JTable(tableModel);
        reportTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        reportTable.setRowHeight(38);
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportTable.setShowVerticalLines(false);
        reportTable.setGridColor(BORDER_COLOR);
        reportTable.setSelectionBackground(TABLE_SELECTION_BG);
        reportTable.setSelectionForeground(TEXT_PRIMARY);
        reportTable.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader tableHeader = reportTable.getTableHeader();
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableHeader.setBackground(TABLE_HEADER_BG);
        tableHeader.setForeground(TEXT_PRIMARY);
        tableHeader.setPreferredSize(new Dimension(0, 38));
        tableHeader.setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        reportTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        reportTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        rightRenderer.setBorder(new EmptyBorder(0, 0, 0, 14));
        reportTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        reportTable.getColumnModel().getColumn(0).setPreferredWidth(360);
        reportTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        reportTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        reportTable.getColumnModel().getColumn(3).setPreferredWidth(180);

        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        tableCard.add(headerBar, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        return tableCard;
    }

    private void bindEvents() {
        btnFilter.addActionListener(e -> handleFilter());
        btnExport.addActionListener(e -> handleExportReport());
    }

    /**
     * Phân tích và kiểm tra chặt chẽ ngày nhập vào theo định dạng yyyy-MM-dd.
     */
    public static LocalDate parseStrictDate(String rawDate, String fieldLabel) {
        String text = rawDate == null ? "" : rawDate.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(fieldLabel + " không được để trống (định dạng yyyy-MM-dd).");
        }
        try {
            LocalDate parsed = LocalDate.parse(text, STRICT_DATE_FMT);
            if (parsed.getYear() < 1900 || parsed.getYear() > 9998) {
                throw new IllegalArgumentException(fieldLabel + " phải có năm trong khoảng 1900 đến 9998.");
            }
            return parsed;
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    fieldLabel + " không hợp lệ (cần đúng định dạng yyyy-MM-dd và là ngày có thật, ví dụ: 2026-12-01).");
        }
    }

    /**
     * Kiểm tra khoảng ngày lọc hợp lệ (Từ ngày <= Đến ngày).
     */
    public static void validateDateRange(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null || toDate == null) {
            throw new IllegalArgumentException("Khoảng ngày thống kê không được để trống.");
        }
        if (fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("'Từ ngày' phải nhỏ hơn hoặc bằng 'Đến ngày'.");
        }
    }

    private void handleFilter() {
        LocalDate fromDate;
        LocalDate toDate;

        try {
            fromDate = parseStrictDate(txtFromDate.getText(), "Ngày bắt đầu");
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
            txtFromDate.requestFocus();
            return;
        }

        try {
            toDate = parseStrictDate(txtToDate.getText(), "Ngày kết thúc");
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
            txtToDate.requestFocus();
            return;
        }

        try {
            validateDateRange(fromDate, toDate);
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
            txtFromDate.requestFocus();
            return;
        }

        applyStatistics(fromDate, toDate);
    }

    private void applyStatistics(LocalDate fromDate, LocalDate toDate) {
        tableModel.setRowCount(0);
        try {
            BigDecimal totalRevenue = reportDAO.getTotalRevenue(fromDate, toDate);
            int totalTickets = reportDAO.getTotalTickets(fromDate, toDate);
            String topMovie = reportDAO.getTopMovie(fromDate, toDate);
            List<MovieRevenueRow> rows = reportDAO.getRevenueByMovie(fromDate, toDate);

            BigDecimal maxMovieRevenue = rows.isEmpty() || rows.get(0).getTotalRevenue() == null
                    ? BigDecimal.ZERO
                    : rows.get(0).getTotalRevenue();

            for (MovieRevenueRow row : rows) {
                BigDecimal revenue = (row.getTotalRevenue() != null) ? row.getTotalRevenue() : BigDecimal.ZERO;
                tableModel.addRow(new Object[]{
                        row.getMovieTitle(),
                        row.getShowtimeCount(),
                        row.getTicketsSold(),
                        formatCurrency(revenue)
                });
            }

            lblTotalRevenueValue.setText(formatCurrency(totalRevenue));
            lblTotalTicketsValue.setText(CURRENCY_FMT.format(totalTickets) + " vé");
            if (rows.isEmpty()) {
                lblTopMovieValue.setText("Chưa có dữ liệu");
                lblTopMovieValue.setToolTipText("Không có vé nào trong khoảng ngày đã chọn");
                lblTopMovieSub.setText("Doanh thu: 0 đ");
            } else {
                lblTopMovieValue.setText(shortenForKpi(topMovie));
                lblTopMovieValue.setToolTipText(topMovie);
                lblTopMovieSub.setText("Doanh thu: " + formatCurrency(maxMovieRevenue));
            }
            lblPeriodNote.setText("Kỳ báo cáo: " + fromDate + " đến " + toDate + " (dữ liệu SQL)");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể truy vấn báo cáo doanh thu từ SQL Server:\n" + ex.getMessage(),
                    "Lỗi SQL",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void handleExportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Xuất báo cáo doanh thu");
        chooser.setSelectedFile(new File("bao_cao_doanh_thu.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV File (*.csv)", "csv"));

        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            // Ghi UTF-8 BOM để Microsoft Excel hiển thị chuẩn tiếng Việt
            writer.write('\uFEFF');
            writer.write("BÁO CÁO THỐNG KÊ DOANH THU RẠP CHIẾU PHIM\n");
            writer.write(lblPeriodNote.getText() + "\n");
            writer.write("Tổng doanh thu," + lblTotalRevenueValue.getText() + "\n");
            writer.write("Tổng số vé đã bán," + lblTotalTicketsValue.getText() + "\n");
            String topMovieText = lblTopMovieValue.getToolTipText() != null
                    ? lblTopMovieValue.getToolTipText()
                    : lblTopMovieValue.getText();
            writer.write("Phim ăn khách nhất," + topMovieText + "\n\n");
            writer.write("Tên phim,Số suất chiếu,Số vé bán,Doanh thu\n");

            for (int row = 0; row < tableModel.getRowCount(); row++) {
                String title = String.valueOf(tableModel.getValueAt(row, 0)).replace("\"", "\"\"");
                String shows = String.valueOf(tableModel.getValueAt(row, 1));
                String tickets = String.valueOf(tableModel.getValueAt(row, 2));
                String revenue = String.valueOf(tableModel.getValueAt(row, 3));
                writer.write(String.format("\"%s\",%s,%s,\"%s\"\n", title, shows, tickets, revenue));
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Đã xuất báo cáo thành công tại:\n" + file.getAbsolutePath(),
                    "Xuất báo cáo",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể ghi file báo cáo: " + ex.getMessage(),
                    "Lỗi xuất file",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static String shortenForKpi(String title) {
        if (title.length() <= 20) {
            return title;
        }
        return title.substring(0, 18) + "...";
    }

    public static String formatCurrency(BigDecimal amount) {
        BigDecimal safe = amount != null ? amount : BigDecimal.ZERO;
        return CURRENCY_FMT.format(safe) + " đ";
    }

    private JPanel createCardPanel(BorderLayout layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(14, 18, 14, 18)
        ));
        return panel;
    }

    private JTextField createDateField(String initialText) {
        JTextField field = new JTextField(initialText);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(118, 36));
        field.setHorizontalAlignment(SwingConstants.CENTER);
        field.putClientProperty("JTextField.placeholderText", "yyyy-MM-dd");
        return field;
    }

    private JButton createActionButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(124, 36));
        return button;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Hàm main chạy thử độc lập ReportPanel với FlatLightLaf.
     */
    public static void main(String[] args) {
        ThemeConfig.apply();

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("JV-10 · Thống kê Doanh thu (SQL Server)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1020, 660);
            frame.setMinimumSize(new Dimension(900, 580));
            frame.setLocationRelativeTo(null);

            JPanel wrapper = new JPanel(new BorderLayout());
            wrapper.setBackground(BG_MAIN);
            wrapper.setBorder(new EmptyBorder(14, 14, 14, 14));
            wrapper.add(new ReportPanel(), BorderLayout.CENTER);

            frame.setContentPane(wrapper);
            frame.setVisible(true);
        });
    }
}
