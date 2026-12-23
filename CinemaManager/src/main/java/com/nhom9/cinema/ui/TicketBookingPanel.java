package com.nhom9.cinema.ui;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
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
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Màn hình Bán vé & Sơ đồ chọn ghế (Quest JV-04 - Lại Văn Lưỡng).
 * Thiết kế theo bố cục 2 phần: Trái 65% (Sơ đồ màn chiếu + lưới ghế 5x5 A1..E5),
 * Phải 35% (Thông tin khách hàng + xem trước Hóa đơn + nút thao tác).
 * Sẵn sàng nhúng vào MainFrame qua MainFrame.CARD_TICKETING.
 */
public class TicketBookingPanel extends JPanel {

    private static final int ROWS = 5;
    private static final int COLS = 5;
    private static final long TICKET_PRICE = 75_000L;

    // Bảng màu đồng bộ với MainFrame và 3 trạng thái ghế theo yêu cầu JV-04
    private static final Color BG_MAIN = new Color(0xF8, 0xFA, 0xFC);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(0xE2, 0xE8, 0xF0);
    private static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A);
    private static final Color TEXT_SECONDARY = new Color(0x47, 0x55, 0x69);

    private static final Color SEAT_AVAILABLE_BG = new Color(0xE2, 0xE8, 0xF0); // Xám nhạt
    private static final Color SEAT_SELECTED_BG = new Color(0x14, 0xB8, 0xA6);  // Xanh ngọc
    private static final Color SEAT_SOLD_BG = new Color(0xEF, 0x44, 0x44);      // Đỏ

    private static final Color PRIMARY_BTN_BG = new Color(0x25, 0x63, 0xEB);
    private static final Color SCREEN_BAR_BG = new Color(0x1E, 0x29, 0x3B);

    // Dữ liệu giả lập Phim & Suất chiếu để test UI độc lập
    private static final String[] SAMPLE_MOVIES = {
            "Lật Mặt 8: Vòng Tay Nắng",
            "Avengers: Doomsday",
            "Doraemon: Bản Giao Hưởng Địa Cầu",
            "Mai (2024)"
    };

    private static final String[] SAMPLE_SHOWTIMES = {
            "09:30 - Phòng 01 (2D)",
            "13:45 - Phòng 02 (2D)",
            "18:15 - Phòng 03 (IMAX)",
            "21:00 - Phòng 01 (2D)"
    };

    // Danh sách ghế giả lập đã bán sẵn theo yêu cầu JV-04: B2, B3, C4
    private static final Set<String> INITIAL_SOLD_SEATS = new HashSet<>(Arrays.asList("B2", "B3", "C4"));

    private final Map<String, JToggleButton> seatButtons = new LinkedHashMap<>();
    private final Set<String> soldSeats = new HashSet<>(INITIAL_SOLD_SEATS);
    private final NumberFormat currencyFormat = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));

    private JComboBox<String> movieComboBox;
    private JComboBox<String> showtimeComboBox;
    private JTextField phoneField;
    private JTextArea invoiceArea;
    private JLabel selectedSummaryLabel;
    private JButton payButton;
    private JButton clearButton;

    public TicketBookingPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(BG_MAIN);
        setBorder(new EmptyBorder(4, 4, 4, 4));

        // 1. Thanh chọn Phim & Suất chiếu ở trên cùng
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

        // Cập nhật bản xem trước hóa đơn ngay khi mở màn hình
        updateInvoicePreview();
    }

    /**
     * Thanh chọn Phim và Suất chiếu ở trên cùng.
     */
    private JPanel createTopFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        bar.setBackground(CARD_BG);
        bar.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        JLabel movieLabel = new JLabel("Chọn Phim:");
        movieLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        movieLabel.setForeground(TEXT_PRIMARY);

        movieComboBox = new JComboBox<>(SAMPLE_MOVIES);
        movieComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        movieComboBox.setPreferredSize(new Dimension(260, 34));

        JLabel showtimeLabel = new JLabel("Suất chiếu:");
        showtimeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        showtimeLabel.setForeground(TEXT_PRIMARY);

        showtimeComboBox = new JComboBox<>(SAMPLE_SHOWTIMES);
        showtimeComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        showtimeComboBox.setPreferredSize(new Dimension(220, 34));

        ActionListener filterListener = e -> updateInvoicePreview();
        movieComboBox.addActionListener(filterListener);
        showtimeComboBox.addActionListener(filterListener);

        bar.add(movieLabel);
        bar.add(movieComboBox);
        bar.add(Box.createHorizontalStrut(8));
        bar.add(showtimeLabel);
        bar.add(showtimeComboBox);

        return bar;
    }

    /**
     * Khung bên trái (65%): Thanh MÀN HÌNH CHIẾU, lưới ghế 5x5 (A1..E5) và chú thích màu.
     */
    private JPanel createSeatMapCard() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(18, 22, 18, 22)
        ));

        // Thanh ngang MÀN HÌNH CHIẾU
        JPanel screenBar = new JPanel(new BorderLayout());
        screenBar.setBackground(SCREEN_BAR_BG);
        screenBar.setPreferredSize(new Dimension(0, 38));
        screenBar.setBorder(new EmptyBorder(6, 12, 6, 12));

        JLabel screenLabel = new JLabel("MÀN HÌNH CHIẾU", SwingConstants.CENTER);
        screenLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        screenLabel.setForeground(Color.WHITE);
        screenBar.add(screenLabel, BorderLayout.CENTER);

        card.add(screenBar, BorderLayout.NORTH);

        // Lưới ghế 5x5: A1..E5
        JPanel seatGrid = new JPanel(new GridLayout(ROWS, COLS, 12, 12));
        seatGrid.setOpaque(false);
        seatGrid.setBorder(new EmptyBorder(8, 16, 8, 16));

        for (int r = 0; r < ROWS; r++) {
            char rowChar = (char) ('A' + r);
            for (int c = 1; c <= COLS; c++) {
                String seatCode = rowChar + String.valueOf(c);
                JToggleButton seatBtn = createSeatButton(seatCode);
                seatButtons.put(seatCode, seatBtn);
                seatGrid.add(seatBtn);
            }
        }

        card.add(seatGrid, BorderLayout.CENTER);

        // Chú thích màu ghế ở dưới cùng
        card.add(createLegendPanel(), BorderLayout.SOUTH);

        return card;
    }

    private JToggleButton createSeatButton(String seatCode) {
        JToggleButton btn = new JToggleButton(seatCode);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(72, 52));

        if (soldSeats.contains(seatCode)) {
            applySoldSeatStyle(btn);
        } else {
            applyAvailableSeatStyle(btn);
        }

        btn.addActionListener(e -> {
            if (soldSeats.contains(seatCode)) {
                return;
            }
            if (btn.isSelected()) {
                applySelectedSeatStyle(btn);
            } else {
                applyAvailableSeatStyle(btn);
            }
            updateInvoicePreview();
        });

        return btn;
    }

    private void applyAvailableSeatStyle(JToggleButton btn) {
        btn.setSelected(false);
        btn.setEnabled(true);
        btn.setBackground(SEAT_AVAILABLE_BG);
        btn.setForeground(TEXT_PRIMARY);
        btn.putClientProperty("FlatLaf.style", "background: #E2E8F0; foreground: #0F172A; hoverBackground: #CBD5E1;");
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

    /**
     * Chú thích 3 trạng thái màu ghế ở dưới sơ đồ.
     */
    private JPanel createLegendPanel() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 6));
        legend.setOpaque(false);
        legend.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));

        legend.add(createLegendItem("Ghế trống (75.000đ)", SEAT_AVAILABLE_BG));
        legend.add(createLegendItem("Đang chọn", SEAT_SELECTED_BG));
        legend.add(createLegendItem("Đã bán", SEAT_SOLD_BG));
        return legend;
    }

    private JPanel createLegendItem(String text, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        item.setOpaque(false);

        JPanel colorBox = new JPanel();
        colorBox.setPreferredSize(new Dimension(18, 18));
        colorBox.setBackground(color);
        colorBox.setBorder(BorderFactory.createLineBorder(new Color(0xCB, 0xD5, 0xE1), 1));

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXT_SECONDARY);

        item.add(colorBox);
        item.add(label);
        return item;
    }

    /**
     * Khung bên phải (35%): SĐT khách hàng, xem trước Hóa đơn, nút Thanh toán & Bỏ chọn hết.
     */
    private JPanel createInvoiceCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(18, 18, 18, 18)
        ));

        // Phần đầu: Tiêu đề + ô nhập SĐT khách hàng
        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("HÓA ĐƠN BÁN VÉ (XEM TRƯỚC)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

        selectedSummaryLabel = new JLabel("Chưa chọn ghế nào");
        selectedSummaryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        selectedSummaryLabel.setForeground(TEXT_SECONDARY);
        selectedSummaryLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel phoneLabel = new JLabel("SĐT khách hàng:");
        phoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        phoneLabel.setForeground(TEXT_PRIMARY);
        phoneLabel.setAlignmentX(LEFT_ALIGNMENT);

        phoneField = new JTextField();
        phoneField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        phoneField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        phoneField.setPreferredSize(new Dimension(0, 36));
        phoneField.putClientProperty("JTextField.placeholderText", "Nhập SĐT khách hàng (vd: 0912345678)");
        phoneField.setAlignmentX(LEFT_ALIGNMENT);
        phoneField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateInvoicePreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateInvoicePreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateInvoicePreview();
            }
        });

        topSection.add(titleLabel);
        topSection.add(Box.createVerticalStrut(4));
        topSection.add(selectedSummaryLabel);
        topSection.add(Box.createVerticalStrut(12));
        topSection.add(phoneLabel);
        topSection.add(Box.createVerticalStrut(6));
        topSection.add(phoneField);

        card.add(topSection, BorderLayout.NORTH);

        // Phần giữa: Khung JTextArea xem trước Hóa đơn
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

        // Phần dưới: Hai nút thao tác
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

    /**
     * Lấy danh sách mã ghế đang được chọn (theo thứ tự A1..E5).
     */
    private List<String> getSelectedSeats() {
        List<String> selected = new ArrayList<>();
        for (Map.Entry<String, JToggleButton> entry : seatButtons.entrySet()) {
            JToggleButton btn = entry.getValue();
            if (btn.isEnabled() && btn.isSelected()) {
                selected.add(entry.getKey());
            }
        }
        return selected;
    }

    /**
     * Cập nhật lại nội dung JTextArea xem trước Hóa đơn và tổng tiền.
     */
    private void updateInvoicePreview() {
        List<String> selected = getSelectedSeats();
        long total = selected.size() * TICKET_PRICE;

        String movie = String.valueOf(movieComboBox.getSelectedItem());
        String showtime = String.valueOf(showtimeComboBox.getSelectedItem());
        String phone = phoneField.getText().trim();
        String customerText = phone.isEmpty() ? "Khách lẻ" : phone;
        String seatListText = selected.isEmpty() ? "(Chưa chọn ghế)" : String.join(", ", selected);

        selectedSummaryLabel.setText(selected.isEmpty()
                ? "Chưa chọn ghế nào"
                : String.format("Đã chọn %d ghế · Tạm tính: %s đ", selected.size(), currencyFormat.format(total)));

        StringBuilder sb = new StringBuilder();
        sb.append("====================================\n");
        sb.append("     RẠP CHIẾU PHIM NHÓM 9\n");
        sb.append("====================================\n");
        sb.append("Phim      : ").append(movie).append("\n");
        sb.append("Suất chiếu: ").append(showtime).append("\n");
        sb.append("SĐT khách : ").append(customerText).append("\n");
        sb.append("------------------------------------\n");
        sb.append("Ghế chọn  : ").append(seatListText).append("\n");
        sb.append("Số lượng  : ").append(selected.size()).append(" vé\n");
        sb.append("Đơn giá   : ").append(currencyFormat.format(TICKET_PRICE)).append(" đ / vé\n");
        sb.append("------------------------------------\n");
        sb.append("TỔNG TIỀN : ").append(currencyFormat.format(total)).append(" đ\n");
        sb.append("====================================\n");

        invoiceArea.setText(sb.toString());
        invoiceArea.setCaretPosition(0);
    }

    /**
     * Reset toàn bộ ghế đang chọn về trạng thái Ghế trống.
     */
    public void clearAllSelectedSeats() {
        for (Map.Entry<String, JToggleButton> entry : seatButtons.entrySet()) {
            String seatCode = entry.getKey();
            if (!soldSeats.contains(seatCode)) {
                applyAvailableSeatStyle(entry.getValue());
            }
        }
        updateInvoicePreview();
    }

    /**
     * Xử lý nút Thanh toán & In vé (chế độ UI demo).
     */
    private void handleCheckout() {
        List<String> selected = getSelectedSeats();
        if (selected.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn ít nhất 1 ghế trước khi thanh toán!",
                    "Chưa chọn ghế",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        long total = selected.size() * TICKET_PRICE;
        String message = String.format(
                "Xác nhận thanh toán %d vé (%s)?\nTổng tiền: %s đ",
                selected.size(),
                String.join(", ", selected),
                currencyFormat.format(total)
        );
        int confirm = JOptionPane.showConfirmDialog(
                this,
                message,
                "Xác nhận Thanh toán & In vé",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            for (String seatCode : selected) {
                soldSeats.add(seatCode);
                applySoldSeatStyle(seatButtons.get(seatCode));
            }
            updateInvoicePreview();
            JOptionPane.showMessageDialog(
                    this,
                    "Thanh toán thành công! Đã xuất vé cho ghế: " + String.join(", ", selected),
                    "In vé thành công",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    /**
     * Hàm main để chạy thử độc lập màn hình Bán vé & Sơ đồ ghế với FlatLightLaf.
     */
    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 8);

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Demo JV-04: Bán vé & Sơ đồ chọn ghế (TicketBookingPanel)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1080, 680);
            frame.setMinimumSize(new Dimension(920, 600));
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
