package com.nhom9.cinema.ui;

import com.nhom9.cinema.model.User;
import com.nhom9.cinema.util.ThemeConfig;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cửa sổ chính (MainFrame) dạng NetBeans JFrameForm kéo thả (tab Design).
 * Hỗ trợ phân quyền Admin / Staff từ LoginFrame (Quest JV-07) và chuyển 6 màn hình bằng CardLayout.
 */
public class MainFrame extends javax.swing.JFrame {

    // Khóa định danh cho từng màn hình trong CardLayout
    public static final String CARD_MOVIES = "MOVIES";
    public static final String CARD_ROOMS = "ROOMS";
    public static final String CARD_SHOWTIMES = "SHOWTIMES";
    public static final String CARD_TICKETING = "TICKETING";
    public static final String CARD_CUSTOMERS = "CUSTOMERS";
    public static final String CARD_REPORTS = "REPORTS";

    private static final Color SIDEBAR_BTN_BG = new Color(0x27, 0x34, 0x49);
    private static final Color SIDEBAR_BTN_ACTIVE = new Color(0x25, 0x63, 0xEB);
    private static final Color BORDER_COLOR = new Color(0xE2, 0xE8, 0xF0);

    private static User sessionUser;

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, String> cardTitles = new LinkedHashMap<>();
    private final Map<String, JPanel> registeredPanels = new LinkedHashMap<>();

    private User activeUser;
    private boolean adminMode = true;

    private MovieManagementPanel moviePanel;
    private RoomManagementPanel roomPanel;
    private ShowtimeManagementPanel showtimePanel;
    private TicketBookingPanel ticketPanel;
    private CustomerPanel customerPanel;
    private ReportPanel reportPanel;

    public MainFrame() {
        this(null);
    }

    public MainFrame(User user) {
        this.activeUser = user;
        initComponents();
        configureAppearance();
        initCardMetadata();
        initPanels();

        if (user != null) {
            setSessionUser(user);
            setCurrentUser(user.getFullName(), user.getRole());
            ticketPanel.setCurrentUserId(user.getUserId());
            applyRolePermissions(user);
        } else {
            adminMode = true;
            lblUserInfo.setText("Người dùng: Chưa đăng nhập (Demo Mode)");
            showCard(CARD_MOVIES);
        }
        setLocationRelativeTo(null);
    }

    public static User getSessionUser() {
        return sessionUser;
    }

    public static void setSessionUser(User user) {
        sessionUser = user;
    }

    private void configureAppearance() {
        pnlHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(0, 24, 0, 24)
        ));

        Cursor hand = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        JButton[] allBtns = {btnMovies, btnRooms, btnShowtimes, btnTicketing, btnCustomers, btnReports, btnLogout};
        for (JButton b : allBtns) {
            b.setCursor(hand);
            b.setBorder(new EmptyBorder(10, 14, 10, 14));
        }

        navButtons.put(CARD_MOVIES, btnMovies);
        navButtons.put(CARD_ROOMS, btnRooms);
        navButtons.put(CARD_SHOWTIMES, btnShowtimes);
        navButtons.put(CARD_TICKETING, btnTicketing);
        navButtons.put(CARD_CUSTOMERS, btnCustomers);
        navButtons.put(CARD_REPORTS, btnReports);
    }

    private void initCardMetadata() {
        cardTitles.put(CARD_MOVIES, "Quản lý Phim");
        cardTitles.put(CARD_ROOMS, "Quản lý Phòng chiếu");
        cardTitles.put(CARD_SHOWTIMES, "Quản lý Suất chiếu");
        cardTitles.put(CARD_TICKETING, "Bán vé & Sơ đồ chọn ghế");
        cardTitles.put(CARD_CUSTOMERS, "Quản lý Khách hàng thành viên");
        cardTitles.put(CARD_REPORTS, "Thống kê Doanh thu");
    }

    private void initPanels() {
        moviePanel = new MovieManagementPanel();
        roomPanel = new RoomManagementPanel();
        showtimePanel = new ShowtimeManagementPanel();
        ticketPanel = new TicketBookingPanel();
        customerPanel = new CustomerPanel();
        reportPanel = new ReportPanel();

        registerPanel(CARD_MOVIES, moviePanel);
        registerPanel(CARD_ROOMS, roomPanel);
        registerPanel(CARD_SHOWTIMES, showtimePanel);
        registerPanel(CARD_TICKETING, ticketPanel);
        registerPanel(CARD_CUSTOMERS, customerPanel);
        registerPanel(CARD_REPORTS, reportPanel);
    }

    /**
     * Phân quyền theo vai trò:
     * - Admin: thấy và mở toàn bộ 6 phân hệ.
     * - Nhân viên bán vé (Staff): chỉ mở Bán vé & Ghế và Khách hàng.
     */
    private void applyRolePermissions(User user) {
        adminMode = user != null && "Admin".equalsIgnoreCase(user.getRole());

        btnMovies.setVisible(adminMode);
        btnRooms.setVisible(adminMode);
        btnShowtimes.setVisible(adminMode);
        btnReports.setVisible(adminMode);

        btnTicketing.setVisible(true);
        btnCustomers.setVisible(true);

        showCard(adminMode ? CARD_MOVIES : CARD_TICKETING);
    }

    public void registerPanel(String cardKey, JPanel panel) {
        JPanel previous = registeredPanels.put(cardKey, panel);
        if (previous != null) {
            contentPanel.remove(previous);
        }
        contentPanel.add(panel, cardKey);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showCard(String cardKey) {
        if (!adminMode && !(CARD_TICKETING.equals(cardKey) || CARD_CUSTOMERS.equals(cardKey))) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tài khoản nhân viên chỉ có quyền truy cập Bán vé & Ghế và Khách hàng.",
                    "Không có quyền truy cập",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        CardLayout layout = (CardLayout) contentPanel.getLayout();
        layout.show(contentPanel, cardKey);
        lblHeaderTitle.setText(cardTitles.getOrDefault(cardKey, "CinemaManager"));

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(cardKey);
            entry.getValue().setBackground(active ? SIDEBAR_BTN_ACTIVE : SIDEBAR_BTN_BG);
        }

        if (CARD_SHOWTIMES.equals(cardKey) && showtimePanel != null) {
            showtimePanel.reloadData();
        } else if (CARD_TICKETING.equals(cardKey) && ticketPanel != null) {
            ticketPanel.reloadData();
        } else if (CARD_CUSTOMERS.equals(cardKey) && customerPanel != null) {
            customerPanel.reloadData();
        } else if (CARD_REPORTS.equals(cardKey) && reportPanel != null) {
            reportPanel.reloadData();
        }
    }

    public void setCurrentUser(String fullName, String role) {
        lblUserInfo.setText("Xin chào: " + fullName + " (" + role + ")");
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
            sessionUser = null;
            activeUser = null;
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlSidebar = new javax.swing.JPanel();
        pnlBrand = new javax.swing.JPanel();
        lblBrand = new javax.swing.JLabel();
        lblSubBrand = new javax.swing.JLabel();
        pnlNavButtons = new javax.swing.JPanel();
        pnlNavGrid = new javax.swing.JPanel();
        btnMovies = new javax.swing.JButton();
        btnRooms = new javax.swing.JButton();
        btnShowtimes = new javax.swing.JButton();
        btnTicketing = new javax.swing.JButton();
        btnCustomers = new javax.swing.JButton();
        btnReports = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        pnlRightWrapper = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblHeaderTitle = new javax.swing.JLabel();
        lblUserInfo = new javax.swing.JLabel();
        contentPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("CinemaManager - Hệ thống Quản lý Rạp chiếu phim (Nhóm 9)");
        setMinimumSize(new java.awt.Dimension(1024, 680));
        setPreferredSize(new java.awt.Dimension(1200, 760));

        pnlSidebar.setBackground(new java.awt.Color(30, 41, 59));
        pnlSidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 14, 20, 14));
        pnlSidebar.setPreferredSize(new java.awt.Dimension(240, 0));
        pnlSidebar.setLayout(new java.awt.BorderLayout(0, 20));

        pnlBrand.setOpaque(false);
        pnlBrand.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblBrand.setForeground(new java.awt.Color(248, 250, 252));
        lblBrand.setText("CINEMA MANAGER");
        pnlBrand.add(lblBrand);

        lblSubBrand.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblSubBrand.setForeground(new java.awt.Color(148, 163, 184));
        lblSubBrand.setText("Nhóm 9 · Java Swing + SQL");
        pnlBrand.add(lblSubBrand);

        pnlSidebar.add(pnlBrand, java.awt.BorderLayout.PAGE_START);

        pnlNavButtons.setOpaque(false);
        pnlNavButtons.setLayout(new java.awt.BorderLayout());

        pnlNavGrid.setOpaque(false);
        pnlNavGrid.setLayout(new java.awt.GridLayout(6, 1, 0, 8));

        btnMovies.setBackground(new java.awt.Color(39, 52, 73));
        btnMovies.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnMovies.setForeground(new java.awt.Color(248, 250, 252));
        btnMovies.setText("Quản lý Phim");
        btnMovies.setBorderPainted(false);
        btnMovies.setFocusPainted(false);
        btnMovies.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnMovies.setPreferredSize(new java.awt.Dimension(212, 44));
        btnMovies.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMoviesActionPerformed(evt);
            }
        });
        pnlNavGrid.add(btnMovies);

        btnRooms.setBackground(new java.awt.Color(39, 52, 73));
        btnRooms.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnRooms.setForeground(new java.awt.Color(248, 250, 252));
        btnRooms.setText("Phòng chiếu");
        btnRooms.setBorderPainted(false);
        btnRooms.setFocusPainted(false);
        btnRooms.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnRooms.setPreferredSize(new java.awt.Dimension(212, 44));
        btnRooms.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRoomsActionPerformed(evt);
            }
        });
        pnlNavGrid.add(btnRooms);

        btnShowtimes.setBackground(new java.awt.Color(39, 52, 73));
        btnShowtimes.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnShowtimes.setForeground(new java.awt.Color(248, 250, 252));
        btnShowtimes.setText("Suất chiếu");
        btnShowtimes.setBorderPainted(false);
        btnShowtimes.setFocusPainted(false);
        btnShowtimes.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnShowtimes.setPreferredSize(new java.awt.Dimension(212, 44));
        btnShowtimes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnShowtimesActionPerformed(evt);
            }
        });
        pnlNavGrid.add(btnShowtimes);

        btnTicketing.setBackground(new java.awt.Color(39, 52, 73));
        btnTicketing.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTicketing.setForeground(new java.awt.Color(248, 250, 252));
        btnTicketing.setText("Bán vé & Ghế");
        btnTicketing.setBorderPainted(false);
        btnTicketing.setFocusPainted(false);
        btnTicketing.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnTicketing.setPreferredSize(new java.awt.Dimension(212, 44));
        btnTicketing.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTicketingActionPerformed(evt);
            }
        });
        pnlNavGrid.add(btnTicketing);

        btnCustomers.setBackground(new java.awt.Color(39, 52, 73));
        btnCustomers.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCustomers.setForeground(new java.awt.Color(248, 250, 252));
        btnCustomers.setText("Khách hàng");
        btnCustomers.setBorderPainted(false);
        btnCustomers.setFocusPainted(false);
        btnCustomers.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnCustomers.setPreferredSize(new java.awt.Dimension(212, 44));
        btnCustomers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCustomersActionPerformed(evt);
            }
        });
        pnlNavGrid.add(btnCustomers);

        btnReports.setBackground(new java.awt.Color(39, 52, 73));
        btnReports.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnReports.setForeground(new java.awt.Color(248, 250, 252));
        btnReports.setText("Thống kê");
        btnReports.setBorderPainted(false);
        btnReports.setFocusPainted(false);
        btnReports.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnReports.setPreferredSize(new java.awt.Dimension(212, 44));
        btnReports.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportsActionPerformed(evt);
            }
        });
        pnlNavGrid.add(btnReports);

        pnlNavButtons.add(pnlNavGrid, java.awt.BorderLayout.PAGE_START);

        pnlSidebar.add(pnlNavButtons, java.awt.BorderLayout.CENTER);

        btnLogout.setBackground(new java.awt.Color(153, 27, 27));
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(248, 250, 252));
        btnLogout.setText("Đăng xuất");
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnLogout.setPreferredSize(new java.awt.Dimension(212, 44));
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        pnlSidebar.add(btnLogout, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(pnlSidebar, java.awt.BorderLayout.LINE_START);

        pnlRightWrapper.setBackground(new java.awt.Color(248, 250, 252));
        pnlRightWrapper.setLayout(new java.awt.BorderLayout());

        pnlHeader.setBackground(new java.awt.Color(255, 255, 255));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        pnlHeader.setPreferredSize(new java.awt.Dimension(0, 60));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblHeaderTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblHeaderTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblHeaderTitle.setText("Quản lý Phim");
        pnlHeader.add(lblHeaderTitle, java.awt.BorderLayout.LINE_START);

        lblUserInfo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblUserInfo.setForeground(new java.awt.Color(71, 85, 105));
        lblUserInfo.setText("Người dùng: Chưa đăng nhập (Demo Mode)");
        pnlHeader.add(lblUserInfo, java.awt.BorderLayout.LINE_END);

        pnlRightWrapper.add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        contentPanel.setBackground(new java.awt.Color(248, 250, 252));
        contentPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        contentPanel.setLayout(new java.awt.CardLayout());
        pnlRightWrapper.add(contentPanel, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlRightWrapper, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnMoviesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMoviesActionPerformed
        showCard(CARD_MOVIES);
    }//GEN-LAST:event_btnMoviesActionPerformed

    private void btnRoomsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRoomsActionPerformed
        showCard(CARD_ROOMS);
    }//GEN-LAST:event_btnRoomsActionPerformed

    private void btnShowtimesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowtimesActionPerformed
        showCard(CARD_SHOWTIMES);
    }//GEN-LAST:event_btnShowtimesActionPerformed

    private void btnTicketingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTicketingActionPerformed
        showCard(CARD_TICKETING);
    }//GEN-LAST:event_btnTicketingActionPerformed

    private void btnCustomersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCustomersActionPerformed
        showCard(CARD_CUSTOMERS);
    }//GEN-LAST:event_btnCustomersActionPerformed

    private void btnReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportsActionPerformed
        showCard(CARD_REPORTS);
    }//GEN-LAST:event_btnReportsActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        handleLogout();
    }//GEN-LAST:event_btnLogoutActionPerformed

    public static void main(String[] args) {
        ThemeConfig.apply();

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCustomers;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnMovies;
    private javax.swing.JButton btnReports;
    private javax.swing.JButton btnRooms;
    private javax.swing.JButton btnShowtimes;
    private javax.swing.JButton btnTicketing;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblSubBrand;
    private javax.swing.JLabel lblUserInfo;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlNavButtons;
    private javax.swing.JPanel pnlNavGrid;
    private javax.swing.JPanel pnlRightWrapper;
    private javax.swing.JPanel pnlSidebar;
    // End of variables declaration//GEN-END:variables
}
