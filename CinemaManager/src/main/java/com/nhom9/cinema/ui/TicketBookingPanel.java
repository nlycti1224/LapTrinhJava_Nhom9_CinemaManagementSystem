package com.nhom9.cinema.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.nhom9.cinema.dao.SeatDAO;
import com.nhom9.cinema.dao.ShowtimeDAO;
import com.nhom9.cinema.dao.TicketDAO;
import com.nhom9.cinema.model.Customer;
import com.nhom9.cinema.model.Seat;
import com.nhom9.cinema.model.Showtime;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Màn hình Bán vé & Sơ đồ chọn ghế (Quest JV-04 & JV-09 - Lại Văn Lưỡng).
 * Kết nối SQL Server qua ShowtimeDAO, SeatDAO và TicketDAO:
 * - Chọn suất chiếu thật từ SQL -> tự động tải danh sách ghế theo phòng & tô đỏ ghế đã bán.
 * - Click chọn nhiều ghế -> tự động tính tổng tiền (bao gồm phụ thu ghế VIP nếu có).
 * - Thanh toán -> lưu vé vào bảng Tickets bằng Transaction, cộng điểm khách hàng thành viên,
 *   xuất hóa đơn hoàn chỉnh và reload lại sơ đồ ghế ngay lập tức.
 */
public class TicketBookingPanel extends JPanel {

    private static final int GRID_COLUMNS = 5;
    private static final int POINTS_PER_TICKET = 10;

    // Bảng màu đồng bộ với MainFrame và 3 trạng thái ghế
    private static final Color BG_MAIN = new Color(0xF8, 0xFA, 0xFC);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(0xE2, 0xE8, 0xF0);
    private static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A);
    private static final Color TEXT_SECONDARY = new Color(0x47, 0x55, 0x69);

    private static final Color SEAT_AVAILABLE_BG = new Color(0xE2, 0xE8, 0xF0); // Xám nhạt
    private static final Color SEAT_VIP_BG = new Color(0xFE, 0xF3, 0xC7);       // Vàng nhạt (ghế VIP)
    private static final Color SEAT_SELECTED_BG = new Color(0x14, 0xB8, 0xA6);  // Xanh ngọc
    private static final Color SEAT_SOLD_BG = new Color(0xEF, 0x44, 0x44);      // Đỏ

    private static final Color PRIMARY_BTN_BG = new Color(0x25, 0x63, 0xEB);
    private static final Color SCREEN_BAR_BG = new Color(0x1E, 0x29, 0x3B);

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ShowtimeDAO showtimeDAO;
    private final SeatDAO seatDAO;
    private final TicketDAO ticketDAO;
    private final NumberFormat currencyFormat = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));

    // Ánh xạ SeatID -> nút ghế & Seat model tương ứng cho suất chiếu đang chọn
    private final Map<Integer, JToggleButton> seatButtons = new LinkedHashMap<>();
    private final Map<Integer, Seat> seatModels = new LinkedHashMap<>();
    private Set<Integer> bookedSeatIds = Collections.emptySet();

    // Mặc định UserID = 1 (admin) khi chạy độc lập trước khi tích hợp LoginFrame (JV-07)
    private int currentUserId = 1;
    private Customer currentCustomer = null;
    private boolean isShowingReceipt = false;
    private boolean isReloadingShowtimes = false;

    private JComboBox<Showtime> showtimeComboBox;
    private JButton refreshButton;
    private JPanel seatGridPanel;
    private JTextField phoneField;
    private JButton findCustomerButton;
    private JLabel customerStatusLabel;
    private JTextArea invoiceArea;
    private JLabel selectedSummaryLabel;
    private JButton payButton;
    private JButton clearButton;

    public TicketBookingPanel() {
        this(new ShowtimeDAO(), new SeatDAO(), new TicketDAO());
    }

    public TicketBookingPanel(ShowtimeDAO showtimeDAO, SeatDAO seatDAO, TicketDAO ticketDAO) {
        this.showtimeDAO = showtimeDAO;
        this.seatDAO = seatDAO;
        this.ticketDAO = ticketDAO;

        setLayout(new BorderLayout(0, 14));
        setBackground(BG_MAIN);
        setBorder(new EmptyBorder(4, 4, 4, 4));

        // 1. Thanh chọn Suất chiếu từ SQL ở trên cùng
        add(createTopFilterBar(), BorderLayout.NORTH);

        // 2. Khu vực chính chia 2 phần: Trái 65% - Phải 35%
        JPanel bodyPanel = new JPanel(new GridBagLayout());
        bodyPanel.setOpaque(false);

        GridBagConstraints leftGbc = new GridBagConstraints();
        leftGbc.gridx = 0;
        leftGbc.gridy = 0;
        leftGbc.weightx = 0.65;
        leftGbc.weighty = 1.0;
        leftGbc.fill = GridBagConstraints.BOTH;
        leftGbc.insets = new Insets(0, 0, 0, 14);
        bodyPanel.add(createSeatMapCard(), leftGbc);

        GridBagConstraints rightGbc = new GridBagConstraints();
        rightGbc.gridx = 1;
        rightGbc.gridy = 0;
        rightGbc.weightx = 0.35;
        rightGbc.weighty = 1.0;
        rightGbc.fill = GridBagConstraints.BOTH;
        bodyPanel.add(createInvoiceCard(), rightGbc);

        add(bodyPanel, BorderLayout.CENTER);

        // Tải dữ liệu suất chiếu & sơ đồ ghế thật từ SQL Server
        reloadData();
    }

    /**
     * Cho phép MainFrame / LoginFrame truyền vào UserID nhân viên đang đăng nhập.
     */
    public void setCurrentUserId(int currentUserId) {
        this.currentUserId = currentUserId;
    }

    /**
     * Tải lại toàn bộ danh sách suất chiếu và sơ đồ ghế của suất chiếu đang chọn.
     */
    public void reloadData() {
        Showtime previouslySelected = (Showtime) showtimeComboBox.getSelectedItem();
        Integer previousId = (previouslySelected != null) ? previouslySelected.getShowtimeId() : null;

        isReloadingShowtimes = true;
        try {
            List<Showtime> showtimes = showtimeDAO.getAll();
            showtimeComboBox.removeAllItems();
            for (Showtime s : showtimes) {
                showtimeComboBox.addItem(s);
            }

            if (showtimes.isEmpty()) {
                clearSeatGridWithMessage("Chưa có suất chiếu nào trong CSDL.");
                invoiceArea.setText("Chưa có dữ liệu suất chiếu từ SQL Server.");
                selectedSummaryLabel.setText("Không có suất chiếu");
                return;
            }

            if (previousId != null) {
                for (int i = 0; i < showtimes.size(); i++) {
                    if (showtimes.get(i).getShowtimeId() == previousId) {
                        showtimeComboBox.setSelectedIndex(i);
                        break;
                    }
                }
            }

            isShowingReceipt = false;
            loadSeatsForSelectedShowtime(true);
        } catch (Exception ex) {
            clearSeatGridWithMessage("Không thể kết nối SQL Server để tải suất chiếu.");
            invoiceArea.setText("Lỗi tải dữ liệu SQL Server:\n" + ex.getMessage());
            selectedSummaryLabel.setText("Lỗi kết nối CSDL");
        } finally {
            isReloadingShowtimes = false;
        }
    }

    private JPanel createTopFilterBar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(CARD_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(10, 16, 10, 16)
        ));

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftControls.setOpaque(false);

        JLabel showtimeLabel = new JLabel("Chọn Suất chiếu:");
        showtimeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        showtimeLabel.setForeground(TEXT_PRIMARY);

        showtimeComboBox = new JComboBox<>();
        showtimeComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        showtimeComboBox.setPreferredSize(new Dimension(520, 36));
        showtimeComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Showtime s) {
                    String timeStr = (s.getStartTime() != null) ? s.getStartTime().format(TIME_FORMATTER) : "";
                    String priceStr = (s.getTicketPrice() != null)
                            ? currencyFormat.format(s.getTicketPrice()) + " đ"
                            : "0 đ";
                    setText(String.format("#%d | %s · %s · %s (%s)",
                            s.getShowtimeId(),
                            s.getMovieTitle(),
                            timeStr,
                            s.getRoomName(),
                            priceStr));
                }
                return this;
            }
        });

        showtimeComboBox.addActionListener(e -> {
            if (!isReloadingShowtimes && showtimeComboBox.getSelectedItem() != null) {
                isShowingReceipt = false;
                loadSeatsForSelectedShowtime(true);
            }
        });

        leftControls.add(showtimeLabel);
        leftControls.add(showtimeComboBox);

        refreshButton = new JButton("Làm mới SQL");
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refreshButton.setPreferredSize(new Dimension(130, 36));
        refreshButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshButton.addActionListener(e -> reloadData());

        bar.add(leftControls, BorderLayout.CENTER);
        bar.add(refreshButton, BorderLayout.EAST);

        return bar;
    }

    private JPanel createSeatMapCard() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(18, 22, 18, 22)
        ));

        JPanel screenBar = new JPanel(new BorderLayout());
        screenBar.setBackground(SCREEN_BAR_BG);
        screenBar.setPreferredSize(new Dimension(0, 38));
        screenBar.setBorder(new EmptyBorder(6, 12, 6, 12));

        JLabel screenLabel = new JLabel("MÀN HÌNH CHIẾU", SwingConstants.CENTER);
        screenLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        screenLabel.setForeground(Color.WHITE);
        screenBar.add(screenLabel, BorderLayout.CENTER);

        card.add(screenBar, BorderLayout.NORTH);

        seatGridPanel = new JPanel(new GridLayout(0, GRID_COLUMNS, 12, 12));
        seatGridPanel.setOpaque(false);
        seatGridPanel.setBorder(new EmptyBorder(8, 16, 8, 16));
        card.add(seatGridPanel, BorderLayout.CENTER);

        card.add(createLegendPanel(), BorderLayout.SOUTH);
        return card;
    }

    private void clearSeatGridWithMessage(String message) {
        seatButtons.clear();
        seatModels.clear();
        seatGridPanel.removeAll();
        seatGridPanel.setLayout(new BorderLayout());
        JLabel emptyLabel = new JLabel(message, SwingConstants.CENTER);
        emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        emptyLabel.setForeground(TEXT_SECONDARY);
        seatGridPanel.add(emptyLabel, BorderLayout.CENTER);
        seatGridPanel.revalidate();
        seatGridPanel.repaint();
    }

    /**
     * Tải danh sách ghế của phòng và tập ghế đã bán cho suất chiếu hiện tại từ SQL Server.
     */
    private void loadSeatsForSelectedShowtime(boolean refreshPreview) {
        Showtime selectedShowtime = (Showtime) showtimeComboBox.getSelectedItem();
        if (selectedShowtime == null) {
            return;
        }

        try {
            List<Seat> seats = seatDAO.getSeatsByRoom(selectedShowtime.getRoomId());
            bookedSeatIds = seatDAO.getBookedSeatIds(selectedShowtime.getShowtimeId());

            seatButtons.clear();
            seatModels.clear();
            seatGridPanel.removeAll();

            if (seats.isEmpty()) {
                clearSeatGridWithMessage("Phòng chiếu này chưa có dữ liệu ghế trong bảng Seats.");
                return;
            }

            seatGridPanel.setLayout(new GridLayout(0, GRID_COLUMNS, 12, 12));
            for (Seat seat : seats) {
                JToggleButton seatBtn = createSeatButton(seat);
                seatButtons.put(seat.getSeatId(), seatBtn);
                seatModels.put(seat.getSeatId(), seat);
                seatGridPanel.add(seatBtn);
            }

            seatGridPanel.revalidate();
            seatGridPanel.repaint();

            if (refreshPreview) {
                updateInvoicePreview();
            }
        } catch (Exception ex) {
            clearSeatGridWithMessage("Lỗi tải sơ đồ ghế: " + ex.getMessage());
        }
    }

    private JToggleButton createSeatButton(Seat seat) {
        boolean isVip = seat.getExtraPrice() != null && seat.getExtraPrice().compareTo(BigDecimal.ZERO) > 0;
        String label = isVip
                ? "<html><center>" + seat.getSeatCode() + "<br><span style='font-size:9px'>VIP</span></center></html>"
                : seat.getSeatCode();

        JToggleButton btn = new JToggleButton(label);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(72, 54));

        if (bookedSeatIds.contains(seat.getSeatId())) {
            applySoldSeatStyle(btn);
        } else {
            applyAvailableSeatStyle(btn, seat);
        }

        btn.addActionListener(e -> {
            if (bookedSeatIds.contains(seat.getSeatId())) {
                return;
            }
            isShowingReceipt = false;
            if (btn.isSelected()) {
                applySelectedSeatStyle(btn);
            } else {
                applyAvailableSeatStyle(btn, seat);
            }
            updateInvoicePreview();
        });

        return btn;
    }

    private void applyAvailableSeatStyle(JToggleButton btn, Seat seat) {
        boolean isVip = seat.getExtraPrice() != null && seat.getExtraPrice().compareTo(BigDecimal.ZERO) > 0;
        btn.setSelected(false);
        btn.setEnabled(true);
        if (isVip) {
            btn.setBackground(SEAT_VIP_BG);
            btn.setForeground(TEXT_PRIMARY);
            btn.putClientProperty("FlatLaf.style", "background: #FEF3C7; foreground: #0F172A; hoverBackground: #FDE68A;");
        } else {
            btn.setBackground(SEAT_AVAILABLE_BG);
            btn.setForeground(TEXT_PRIMARY);
            btn.putClientProperty("FlatLaf.style", "background: #E2E8F0; foreground: #0F172A; hoverBackground: #CBD5E1;");
        }
    }

    private void applySelectedSeatStyle(JToggleButton btn) {
        btn.setSelected(true);
        btn.setEnabled(true);
        btn.setBackground(SEAT_SELECTED_BG);
        btn.setForeground(Color.WHITE);
        btn.putClientProperty("FlatLaf.style", "background: #14B8A6; foreground: #FFFFFF; selectedBackground: #14B8A6; selectedForeground: #FFFFFF; hoverBackground: #0D9488;");
    }

    private void applySoldSeatStyle(JToggleButton btn) {
        btn.setSelected(false);
        btn.setEnabled(false);
        btn.setBackground(SEAT_SOLD_BG);
        btn.setForeground(Color.WHITE);
        btn.putClientProperty("FlatLaf.style", "disabledBackground: #EF4444; disabledText: #FFFFFF;");
    }

    private JPanel createLegendPanel() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 6));
        legend.setOpaque(false);
        legend.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));

        legend.add(createLegendItem("Ghế thường", SEAT_AVAILABLE_BG));
        legend.add(createLegendItem("Ghế VIP (+phụ thu)", SEAT_VIP_BG));
        legend.add(createLegendItem("Đang chọn", SEAT_SELECTED_BG));
        legend.add(createLegendItem("Đã bán", SEAT_SOLD_BG));
        return legend;
    }

    private JPanel createLegendItem(String text, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        item.setOpaque(false);

        JPanel colorBox = new JPanel();
        colorBox.setPreferredSize(new Dimension(16, 16));
        colorBox.setBackground(color);
        colorBox.setBorder(BorderFactory.createLineBorder(new Color(0xCB, 0xD5, 0xE1), 1));

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(TEXT_SECONDARY);

        item.add(colorBox);
        item.add(label);
        return item;
    }

    private JPanel createInvoiceCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(18, 18, 18, 18)
        ));

        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("HÓA ĐƠN BÁN VÉ");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

        selectedSummaryLabel = new JLabel("Chưa chọn ghế nào");
        selectedSummaryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        selectedSummaryLabel.setForeground(TEXT_SECONDARY);
        selectedSummaryLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel phoneLabel = new JLabel("SĐT khách hàng (tích điểm):");
        phoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        phoneLabel.setForeground(TEXT_PRIMARY);
        phoneLabel.setAlignmentX(LEFT_ALIGNMENT);

        JPanel phoneRow = new JPanel(new BorderLayout(8, 0));
        phoneRow.setOpaque(false);
        phoneRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        phoneRow.setAlignmentX(LEFT_ALIGNMENT);

        phoneField = new JTextField();
        phoneField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        phoneField.setPreferredSize(new Dimension(0, 36));
        phoneField.putClientProperty("JTextField.placeholderText", "Nhập SĐT thành viên (bỏ trống = khách lẻ)");
        phoneField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                currentCustomer = null;
                customerStatusLabel.setText("Để trống = Khách lẻ (bấm Tìm để kiểm tra SĐT)");
                customerStatusLabel.setForeground(TEXT_SECONDARY);
                if (!isShowingReceipt) {
                    updateInvoicePreview();
                }
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                insertUpdate(e);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                insertUpdate(e);
            }
        });

        findCustomerButton = new JButton("Tìm");
        findCustomerButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        findCustomerButton.setPreferredSize(new Dimension(64, 36));
        findCustomerButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        findCustomerButton.addActionListener(e -> lookupCustomerByPhone());

        phoneRow.add(phoneField, BorderLayout.CENTER);
        phoneRow.add(findCustomerButton, BorderLayout.EAST);

        customerStatusLabel = new JLabel("Để trống = Khách lẻ (bấm Tìm để kiểm tra SĐT)");
        customerStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        customerStatusLabel.setForeground(TEXT_SECONDARY);
        customerStatusLabel.setAlignmentX(LEFT_ALIGNMENT);

        topSection.add(titleLabel);
        topSection.add(Box.createVerticalStrut(4));
        topSection.add(selectedSummaryLabel);
        topSection.add(Box.createVerticalStrut(12));
        topSection.add(phoneLabel);
        topSection.add(Box.createVerticalStrut(6));
        topSection.add(phoneRow);
        topSection.add(Box.createVerticalStrut(4));
        topSection.add(customerStatusLabel);

        card.add(topSection, BorderLayout.NORTH);

        invoiceArea = new JTextArea();
        invoiceArea.setEditable(false);
        invoiceArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        invoiceArea.setForeground(TEXT_PRIMARY);
        invoiceArea.setBackground(new Color(0xF8, 0xFA, 0xFC));
        invoiceArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        invoiceArea.setLineWrap(true);
        invoiceArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(invoiceArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        card.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setOpaque(false);

        clearButton = new JButton("Bỏ chọn hết");
        clearButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        clearButton.setPreferredSize(new Dimension(0, 40));
        clearButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearButton.addActionListener(e -> clearAllSelectedSeats());

        payButton = new JButton("Thanh toán & In vé");
        payButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        payButton.setBackground(PRIMARY_BTN_BG);
        payButton.setForeground(Color.WHITE);
        payButton.setPreferredSize(new Dimension(0, 40));
        payButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        payButton.putClientProperty("FlatLaf.style", "background: #2563EB; foreground: #FFFFFF; hoverBackground: #1D4ED8;");
        payButton.addActionListener(e -> handleCheckout());

        buttonPanel.add(clearButton);
        buttonPanel.add(payButton);

        card.add(buttonPanel, BorderLayout.SOUTH);
        return card;
    }

    private void lookupCustomerByPhone() {
        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            currentCustomer = null;
            customerStatusLabel.setText("Chế độ: Khách lẻ (không tích điểm)");
            customerStatusLabel.setForeground(TEXT_SECONDARY);
            if (!isShowingReceipt) {
                updateInvoicePreview();
            }
            return;
        }
        try {
            Customer found = ticketDAO.findCustomerByPhone(phone);
            currentCustomer = found;
            if (found != null) {
                customerStatusLabel.setText(String.format("Thành viên: %s (%d điểm)",
                        found.getFullName(), found.getPoints()));
                customerStatusLabel.setForeground(new Color(0x0F, 0x76, 0x6E));
            } else {
                customerStatusLabel.setText("Không tìm thấy SĐT thành viên -> bán vé khách lẻ");
                customerStatusLabel.setForeground(new Color(0xB4, 0x53, 0x09));
            }
            if (!isShowingReceipt) {
                updateInvoicePreview();
            }
        } catch (Exception ex) {
            customerStatusLabel.setText("Lỗi tra cứu khách hàng: " + ex.getMessage());
            customerStatusLabel.setForeground(SEAT_SOLD_BG);
        }
    }

    private List<Seat> getSelectedSeats() {
        List<Seat> selected = new ArrayList<>();
        for (Map.Entry<Integer, JToggleButton> entry : seatButtons.entrySet()) {
            JToggleButton btn = entry.getValue();
            if (btn.isEnabled() && btn.isSelected()) {
                Seat seat = seatModels.get(entry.getKey());
                if (seat != null) {
                    selected.add(seat);
                }
            }
        }
        return selected;
    }

    private BigDecimal calculateSeatPrice(Showtime showtime, Seat seat) {
        BigDecimal base = (showtime.getTicketPrice() != null) ? showtime.getTicketPrice() : BigDecimal.ZERO;
        BigDecimal extra = (seat.getExtraPrice() != null) ? seat.getExtraPrice() : BigDecimal.ZERO;
        return base.add(extra);
    }

    private BigDecimal calculateTotal(Showtime showtime, List<Seat> selected) {
        BigDecimal total = BigDecimal.ZERO;
        for (Seat s : selected) {
            total = total.add(calculateSeatPrice(showtime, s));
        }
        return total;
    }

    private void updateInvoicePreview() {
        Showtime showtime = (Showtime) showtimeComboBox.getSelectedItem();
        if (showtime == null) {
            return;
        }
        List<Seat> selected = getSelectedSeats();
        BigDecimal total = calculateTotal(showtime, selected);

        selectedSummaryLabel.setText(selected.isEmpty()
                ? "Chưa chọn ghế nào"
                : String.format("Đã chọn %d ghế · Tạm tính: %s đ", selected.size(), currencyFormat.format(total)));

        invoiceArea.setText(buildInvoiceText(showtime, selected, total, false, 0));
        invoiceArea.setCaretPosition(0);
    }

    private String buildInvoiceText(Showtime showtime, List<Seat> seats, BigDecimal total,
                                    boolean paid, int earnedPoints) {
        String timeStr = (showtime.getStartTime() != null) ? showtime.getStartTime().format(TIME_FORMATTER) : "";
        String phone = phoneField.getText().trim();
        String customerText;
        if (currentCustomer != null) {
            customerText = currentCustomer.getFullName() + " (" + currentCustomer.getPhone() + ")";
        } else if (!phone.isEmpty()) {
            customerText = phone + " (Khách lẻ)";
        } else {
            customerText = "Khách lẻ";
        }

        StringBuilder seatDetail = new StringBuilder();
        if (seats.isEmpty()) {
            seatDetail.append("(Chưa chọn ghế)");
        } else {
            for (int i = 0; i < seats.size(); i++) {
                Seat s = seats.get(i);
                if (i > 0) {
                    seatDetail.append(", ");
                }
                seatDetail.append(s.getSeatCode());
                if (s.getExtraPrice() != null && s.getExtraPrice().compareTo(BigDecimal.ZERO) > 0) {
                    seatDetail.append(" [VIP]");
                }
            }
        }

        BigDecimal basePrice = (showtime.getTicketPrice() != null) ? showtime.getTicketPrice() : BigDecimal.ZERO;

        StringBuilder sb = new StringBuilder();
        sb.append("====================================\n");
        sb.append("     RẠP CHIẾU PHIM NHÓM 9\n");
        sb.append(paid ? "       HÓA ĐƠN THANH TOÁN\n" : "      HÓA ĐƠN (XEM TRƯỚC)\n");
        sb.append("====================================\n");
        sb.append("Suất chiếu: #").append(showtime.getShowtimeId()).append(" · ").append(timeStr).append("\n");
        sb.append("Phim      : ").append(showtime.getMovieTitle()).append("\n");
        sb.append("Phòng     : ").append(showtime.getRoomName()).append("\n");
        sb.append("Khách hàng: ").append(customerText).append("\n");
        if (paid) {
            sb.append("Ngày xuất : ").append(LocalDateTime.now().format(TIME_FORMATTER)).append("\n");
        }
        sb.append("------------------------------------\n");
        sb.append("Ghế chọn  : ").append(seatDetail).append("\n");
        sb.append("Số lượng  : ").append(seats.size()).append(" vé\n");
        sb.append("Giá gốc   : ").append(currencyFormat.format(basePrice)).append(" đ / vé\n");
        sb.append("------------------------------------\n");
        sb.append("TỔNG TIỀN : ").append(currencyFormat.format(total)).append(" đ\n");
        if (paid && earnedPoints > 0) {
            sb.append("Điểm cộng : +").append(earnedPoints).append(" điểm thành viên\n");
        }
        sb.append("Trạng thái: ").append(paid ? "ĐÃ THANH TOÁN (LƯU SQL)" : "CHƯA THANH TOÁN").append("\n");
        sb.append("====================================\n");
        return sb.toString();
    }

    /**
     * Reset toàn bộ ghế đang chọn về trạng thái Ghế trống.
     */
    public void clearAllSelectedSeats() {
        isShowingReceipt = false;
        for (Map.Entry<Integer, JToggleButton> entry : seatButtons.entrySet()) {
            int seatId = entry.getKey();
            if (!bookedSeatIds.contains(seatId)) {
                applyAvailableSeatStyle(entry.getValue(), seatModels.get(seatId));
            }
        }
        updateInvoicePreview();
    }

    /**
     * Lưu vé đã chọn vào SQL Server bằng Transaction và xuất hóa đơn.
     */
    private void handleCheckout() {
        Showtime showtime = (Showtime) showtimeComboBox.getSelectedItem();
        if (showtime == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn suất chiếu!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Seat> selected = getSelectedSeats();
        if (selected.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn ít nhất 1 ghế trước khi thanh toán!",
                    "Chưa chọn ghế",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Kiểm tra khách hàng thành viên theo SĐT (nếu có nhập)
        String phone = phoneField.getText().trim();
        Integer customerId = null;
        if (!phone.isEmpty()) {
            try {
                currentCustomer = ticketDAO.findCustomerByPhone(phone);
                if (currentCustomer != null) {
                    customerId = currentCustomer.getCustomerId();
                    customerStatusLabel.setText(String.format("Thành viên: %s (%d điểm)",
                            currentCustomer.getFullName(), currentCustomer.getPoints()));
                    customerStatusLabel.setForeground(new Color(0x0F, 0x76, 0x6E));
                } else {
                    int walkIn = JOptionPane.showConfirmDialog(
                            this,
                            "Không tìm thấy khách hàng thành viên với SĐT \"" + phone + "\".\n"
                                    + "Tiếp tục bán vé cho Khách lẻ (không cộng điểm)?",
                            "Khách hàng chưa đăng ký",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE
                    );
                    if (walkIn != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Lỗi tra cứu khách hàng: " + ex.getMessage(),
                        "Lỗi SQL",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        BigDecimal total = calculateTotal(showtime, selected);
        StringBuilder codes = new StringBuilder();
        for (int i = 0; i < selected.size(); i++) {
            if (i > 0) codes.append(", ");
            codes.append(selected.get(i).getSeatCode());
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                String.format("Xác nhận thanh toán %d vé (%s)?\nTổng tiền: %s đ",
                        selected.size(), codes, currencyFormat.format(total)),
                "Xác nhận Thanh toán & In vé",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        double unitPrice = (showtime.getTicketPrice() != null) ? showtime.getTicketPrice().doubleValue() : 0.0;
        try {
            boolean ok = ticketDAO.bookTickets(showtime.getShowtimeId(), selected, customerId, currentUserId, unitPrice);
            if (ok) {
                int earnedPoints = (customerId != null) ? selected.size() * POINTS_PER_TICKET : 0;
                if (currentCustomer != null && earnedPoints > 0) {
                    currentCustomer.setPoints(currentCustomer.getPoints() + earnedPoints);
                    customerStatusLabel.setText(String.format("Thành viên: %s (%d điểm)",
                            currentCustomer.getFullName(), currentCustomer.getPoints()));
                }

                // In hóa đơn hoàn chỉnh sang khung phải và khóa các ghế vừa bán ngay lập tức
                isShowingReceipt = true;
                invoiceArea.setText(buildInvoiceText(showtime, selected, total, true, earnedPoints));
                invoiceArea.setCaretPosition(0);
                selectedSummaryLabel.setText("Đã xuất hóa đơn thành công (" + selected.size() + " vé)");

                loadSeatsForSelectedShowtime(false);

                String msg = "Thanh toán & lưu SQL thành công " + selected.size() + " vé (" + codes + ")!";
                if (earnedPoints > 0) {
                    msg += "\nĐã cộng +" + earnedPoints + " điểm cho khách hàng " + currentCustomer.getFullName() + ".";
                }
                JOptionPane.showMessageDialog(this, msg, "Bán vé thành công", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể lưu vé xuống SQL Server:\n" + ex.getMessage(),
                    "Lỗi thanh toán",
                    JOptionPane.ERROR_MESSAGE
            );
            isShowingReceipt = false;
            loadSeatsForSelectedShowtime(true);
        }
    }

    /**
     * Hàm main để chạy thử trực tiếp màn hình Bán vé nối SQL Server với FlatLightLaf.
     */
    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 8);

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("JV-09: Bán vé & Sơ đồ ghế (SQL Server)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1120, 700);
            frame.setMinimumSize(new Dimension(940, 620));
            frame.setLocationRelativeTo(null);

            JPanel wrapper = new JPanel(new BorderLayout());
            wrapper.setBackground(BG_MAIN);
            wrapper.setBorder(new EmptyBorder(14, 14, 14, 14));
            wrapper.add(new TicketBookingPanel(), BorderLayout.CENTER);

            frame.setContentPane(wrapper);
            frame.setVisible(true);
        });
    }
}
