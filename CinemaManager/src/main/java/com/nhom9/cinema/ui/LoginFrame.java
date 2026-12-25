package com.nhom9.cinema.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.nhom9.cinema.dao.UserDAO;
import com.nhom9.cinema.model.User;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Màn hình Đăng nhập (NetBeans JFrameForm - hỗ trợ kéo thả trong tab Design).
 * Thuộc Quest JV-07: xác thực tài khoản với bảng dbo.Users và phân quyền vào MainFrame.
 */
public class LoginFrame extends javax.swing.JFrame {

    private final UserDAO userDAO = new UserDAO();
    private char defaultEchoChar;

    public LoginFrame() {
        initComponents();
        defaultEchoChar = txtPassword.getEchoChar();
        getRootPane().setDefaultButton(btnLogin);
        setSize(460, 380);
        setLocationRelativeTo(null);
        txtUsername.requestFocusInWindow();
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty()) {
            lblStatus.setText("Vui lòng nhập tên đăng nhập.");
            txtUsername.requestFocusInWindow();
            return;
        }
        if (password.isEmpty()) {
            lblStatus.setText("Vui lòng nhập mật khẩu.");
            txtPassword.requestFocusInWindow();
            return;
        }

        try {
            User user = userDAO.authenticate(username, password);
            if (user == null) {
                lblStatus.setText("Sai tên đăng nhập hoặc mật khẩu!");
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
                return;
            }

            lblStatus.setText(" ");
            MainFrame.setSessionUser(user);
            MainFrame mainFrame = new MainFrame(user);
            mainFrame.setVisible(true);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể kết nối SQL Server (CinemaDB):\n" + ex.getMessage(),
                    "Lỗi đăng nhập",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblBrand = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        pnlForm = new javax.swing.JPanel();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        chkShowPassword = new javax.swing.JCheckBox();
        lblStatus = new javax.swing.JLabel();
        pnlButtons = new javax.swing.JPanel();
        btnExit = new javax.swing.JButton();
        btnLogin = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Đăng nhập - CinemaManager (Nhóm 9)");
        setResizable(false);

        pnlHeader.setBackground(new java.awt.Color(30, 41, 59));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 28, 20, 28));
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblBrand.setForeground(new java.awt.Color(248, 250, 252));
        lblBrand.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBrand.setText("CINEMA MANAGER");
        pnlHeader.add(lblBrand);

        lblSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(148, 163, 184));
        lblSubtitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubtitle.setText("Đăng nhập hệ thống Quản lý Rạp chiếu phim · Nhóm 9");
        pnlHeader.add(lblSubtitle);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));
        pnlForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 36, 10, 36));
        pnlForm.setLayout(new java.awt.GridLayout(6, 1, 0, 6));

        lblUsername.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblUsername.setForeground(new java.awt.Color(15, 23, 42));
        lblUsername.setText("Tên đăng nhập:");
        pnlForm.add(lblUsername);

        txtUsername.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtUsername.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUsernameActionPerformed(evt);
            }
        });
        pnlForm.add(txtUsername);

        lblPassword.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPassword.setForeground(new java.awt.Color(15, 23, 42));
        lblPassword.setText("Mật khẩu:");
        pnlForm.add(lblPassword);

        txtPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPasswordActionPerformed(evt);
            }
        });
        pnlForm.add(txtPassword);

        chkShowPassword.setBackground(new java.awt.Color(255, 255, 255));
        chkShowPassword.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        chkShowPassword.setText("Hiện mật khẩu");
        chkShowPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkShowPasswordActionPerformed(evt);
            }
        });
        pnlForm.add(chkShowPassword);

        lblStatus.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(220, 38, 38));
        lblStatus.setText(" ");
        pnlForm.add(lblStatus);

        getContentPane().add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlButtons.setBackground(new java.awt.Color(248, 250, 252));
        pnlButtons.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 36, 18, 36));
        pnlButtons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        btnExit.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnExit.setText("Thoát");
        btnExit.setPreferredSize(new java.awt.Dimension(96, 36));
        btnExit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExitActionPerformed(evt);
            }
        });
        pnlButtons.add(btnExit);

        btnLogin.setBackground(new java.awt.Color(37, 99, 235));
        btnLogin.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLogin.setForeground(new java.awt.Color(255, 255, 255));
        btnLogin.setText("Đăng nhập");
        btnLogin.setPreferredSize(new java.awt.Dimension(128, 36));
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });
        pnlButtons.add(btnLogin);

        getContentPane().add(pnlButtons, java.awt.BorderLayout.PAGE_END);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        performLogin();
    }//GEN-LAST:event_btnLoginActionPerformed

    private void btnExitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExitActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btnExitActionPerformed

    private void txtUsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsernameActionPerformed
        txtPassword.requestFocusInWindow();
    }//GEN-LAST:event_txtUsernameActionPerformed

    private void txtPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPasswordActionPerformed
        performLogin();
    }//GEN-LAST:event_txtPasswordActionPerformed

    private void chkShowPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkShowPasswordActionPerformed
        txtPassword.setEchoChar(chkShowPassword.isSelected() ? (char) 0 : defaultEchoChar);
    }//GEN-LAST:event_chkShowPasswordActionPerformed

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 8);

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExit;
    private javax.swing.JButton btnLogin;
    private javax.swing.JCheckBox chkShowPassword;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
