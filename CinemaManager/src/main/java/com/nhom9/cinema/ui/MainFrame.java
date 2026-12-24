package com.nhom9.cinema.ui;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cửa sổ chính (MainFrame) của hệ thống Quản lý Rạp chiếu phim - Nhóm 9.
 * Sử dụng giao diện FlatLaf, thanh Sidebar bên trái và CardLayout ở trung tâm
 * để các phân hệ (JV-03, JV-04, JV-05) lắp JPanel vào nhanh chóng.
 */
public class MainFrame extends JFrame {

    // Khóa định danh cho từng màn hình trong CardLayout (dùng khi registerPanel / showCard)
    public static final String CARD_MOVIES = "MOVIES";
    public static final String CARD_ROOMS = "ROOMS";
    public static final String CARD_SHOWTIMES = "SHOWTIMES";
    public static final String CARD_TICKETING = "TICKETING";
    public static final String CARD_CUSTOMERS = "CUSTOMERS";
    public static final String CARD_REPORTS = "REPORTS";

    // Bảng màu giao diện chủ đạo
    private static final Color SIDEBAR_BG = new Color(0x1E, 0x29, 0x3B);
    private static final Color SIDEBAR_BTN_BG = new Color(0x27, 0x34, 0x49);
    private static final Color SIDEBAR_BTN_ACTIVE = new Color(0x25, 0x63, 0xEB);
    private static final Color SIDEBAR_TEXT = new Color(0xF8, 0xFA, 0xFC);
    private static final Color SIDEBAR_MUTED = new Color(0x94, 0xA3, 0xB8);
    private static final Color LOGOUT_BTN_BG = new Color(0x99, 0x1B, 0x1B);
    private static final Color CONTENT_BG = new Color(0xF8, 0xFA, 0xFC);
    private static final Color BORDER_COLOR = new Color(0xE2, 0xE8, 0xF0);
    private static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A);
    private static final Color TEXT_SECONDARY = new Color(0x47, 0x55, 0x69);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, String> cardTitles = new LinkedHashMap<>();
    private final Map<String, JPanel> registeredPanels = new LinkedHashMap<>();

    private JLabel headerTitleLabel;
    private JLabel userInfoLabel;
    private MovieManagementPanel moviePanel;
    private RoomManagementPanel roomPanel;
    private ShowtimeManagementPanel showtimePanel;

    public MainFrame() {
        setTitle("CinemaManager - Hệ thống Quản lý Rạp chiếu phim (Nhóm 9)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Khai báo tiêu đề hiển thị trên Top Header cho từng card
        cardTitles.put(CARD_MOVIES, "Quản lý Phim");
        cardTitles.put(CARD_ROOMS, "Quản lý Phòng chiếu");
        cardTitles.put(CARD_SHOWTIMES, "Quản lý Suất chiếu");
        cardTitles.put(CARD_TICKETING, "Bán vé & Sơ đồ chọn ghế");
        cardTitles.put(CARD_CUSTOMERS, "Quản lý Khách hàng thành viên");
        cardTitles.put(CARD_REPORTS, "Thống kê Doanh thu");

        // 1. Dựng thanh Sidebar bên trái (240px)
        add(createSidebar(), BorderLayout.WEST);

        // 2. Dựng khu vực bên phải gồm Top Header + Content (CardLayout)
        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setBackground(CONTENT_BG);
        rightWrapper.add(createHeader(), BorderLayout.NORTH);

        contentPanel.setBackground(CONTENT_BG);
        contentPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        initPanels();
        rightWrapper.add(contentPanel, BorderLayout.CENTER);

        add(rightWrapper, BorderLayout.CENTER);

        // Mặc định mở màn hình đầu tiên
        showCard(CARD_MOVIES);
    }

    /**
     * Tạo thanh điều hướng Sidebar bên trái với 5 nút:
     * 4 phân hệ chính + nút Đăng xuất ở cuối.
     */
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 14, 20, 14));

        // Logo / Tiêu đề hệ thống
        JLabel brandLabel = new JLabel("CINEMA MANAGER");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brandLabel.setForeground(SIDEBAR_TEXT);
        brandLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subBrandLabel = new JLabel("Nhóm 9 · Java Swing + SQL");
        subBrandLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subBrandLabel.setForeground(SIDEBAR_MUTED);
        subBrandLabel.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(brandLabel);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(subBrandLabel);
        sidebar.add(Box.createVerticalStrut(24));

        // 6 nút chuyển màn hình phân hệ
        addNavButton(sidebar, "Quản lý Phim", CARD_MOVIES);
        sidebar.add(Box.createVerticalStrut(8));
        addNavButton(sidebar, "Phòng chiếu", CARD_ROOMS);
        sidebar.add(Box.createVerticalStrut(8));
        addNavButton(sidebar, "Suất chiếu", CARD_SHOWTIMES);
        sidebar.add(Box.createVerticalStrut(8));
        addNavButton(sidebar, "Bán vé & Ghế", CARD_TICKETING);
        sidebar.add(Box.createVerticalStrut(8));
        addNavButton(sidebar, "Khách hàng", CARD_CUSTOMERS);
        sidebar.add(Box.createVerticalStrut(8));
        addNavButton(sidebar, "Thống kê", CARD_REPORTS);

        // Đẩy nút Đăng xuất xuống sát đáy Sidebar
        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = createStyledSidebarButton("Đăng xuất", LOGOUT_BTN_BG);
        btnLogout.addActionListener(e -> handleLogout());
        sidebar.add(btnLogout);

        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String text, String cardKey) {
        JButton btn = createStyledSidebarButton(text, SIDEBAR_BTN_BG);
        btn.addActionListener(e -> showCard(cardKey));
        navButtons.put(cardKey, btn);
        sidebar.add(btn);
    }

    private JButton createStyledSidebarButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(SIDEBAR_TEXT);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setPreferredSize(new Dimension(212, 44));
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        return btn;
    }

    /**
     * Tạo thanh Header phía trên hiển thị tên phân hệ đang mở và tài khoản hiện tại.
     */
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 60));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(0, 24, 0, 24)
        ));

        headerTitleLabel = new JLabel("Quản lý Phim");
        headerTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerTitleLabel.setForeground(TEXT_PRIMARY);

        userInfoLabel = new JLabel("Người dùng: Chưa đăng nhập (Demo Mode)");
        userInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userInfoLabel.setForeground(TEXT_SECONDARY);

        header.add(headerTitleLabel, BorderLayout.WEST);
        header.add(userInfoLabel, BorderLayout.EAST);
        return header;
    }

    /**
     * Khởi tạo và gắn toàn bộ 6 panel giao diện phân hệ vào CardLayout.
     */
    private void initPanels() {
        moviePanel = new MovieManagementPanel();
        roomPanel = new RoomManagementPanel();
        showtimePanel = new ShowtimeManagementPanel();
        registerPanel(CARD_MOVIES, moviePanel);
        registerPanel(CARD_ROOMS, roomPanel);
        registerPanel(CARD_SHOWTIMES, showtimePanel);
        registerPanel(CARD_TICKETING, new TicketBookingPanel());
        registerPanel(CARD_CUSTOMERS, new CustomerPanel());
        registerPanel(CARD_REPORTS, new ReportPanel());
    }

    /**
     * Cho phép các phân hệ lắp JPanel thật vào CardLayout (tự gỡ panel cũ nếu trùng cardKey).
     *
     * @param cardKey Hằng số CARD_* của MainFrame
     * @param panel   JPanel giao diện phân hệ
     */
    public void registerPanel(String cardKey, JPanel panel) {
        JPanel previous = registeredPanels.put(cardKey, panel);
        if (previous != null) {
            contentPanel.remove(previous);
        }
        contentPanel.add(panel, cardKey);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * Chuyển màn hình hiển thị ở khu vực chính và cập nhật trạng thái nút Sidebar.
     *
     * @param cardKey Hằng số CARD_* của MainFrame
     */
    public void showCard(String cardKey) {
        cardLayout.show(contentPanel, cardKey);
        headerTitleLabel.setText(cardTitles.getOrDefault(cardKey, "CinemaManager"));

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(cardKey);
            entry.getValue().setBackground(active ? SIDEBAR_BTN_ACTIVE : SIDEBAR_BTN_BG);
        }

        if (CARD_SHOWTIMES.equals(cardKey) && showtimePanel != null) {
            showtimePanel.reloadData();
        }
    }

    /**
     * Cập nhật thông tin tài khoản đang đăng nhập lên Header (sẽ gọi từ LoginFrame ở JV-07).
     */
    public void setCurrentUser(String fullName, String role) {
        userInfoLabel.setText("Xin chào: " + fullName + " (" + role + ")");
    }

    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn đăng xuất khỏi hệ thống?",
                "Xác nhận đăng xuất",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            // Ở JV-07 sẽ mở lại LoginFrame tại đây
            dispose();
        }
    }

    /**
     * Khởi chạy giao diện FlatLaf và mở MainFrame.
     */
    public static void main(String[] args) {
        // Cài đặt FlatLaf trước khi tạo bất kỳ component Swing nào
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 8);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
