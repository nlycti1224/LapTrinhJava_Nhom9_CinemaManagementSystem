package com.nhom9.cinema.ui;

import com.nhom9.cinema.dao.CustomerDAO;
import com.nhom9.cinema.model.Customer;
import com.nhom9.cinema.util.ThemeConfig;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.RowFilter;

/**
 * Màn hình Quản lý Khách hàng thành viên (Quest JV-05 / JV-10).
 * Cho phép nhập thông tin khách hàng, tìm kiếm theo SĐT hoặc Họ tên,
 * thực hiện Thêm / Sửa / Xóa / Làm mới đồng bộ trực tiếp với SQL Server (CinemaDB).
 */
public class CustomerPanel extends JPanel {

    // Bảng màu đồng bộ với MainFrame
    private static final Color BG_MAIN = new Color(0xF8, 0xFA, 0xFC);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(0xE2, 0xE8, 0xF0);
    private static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A);
    private static final Color TEXT_SECONDARY = new Color(0x47, 0x55, 0x69);

    private static final Color BTN_PRIMARY = new Color(0x25, 0x63, 0xEB);
    private static final Color BTN_WARNING = new Color(0xD9, 0x77, 0x06);
    private static final Color BTN_DANGER = new Color(0xDC, 0x26, 0x26);
    private static final Color BTN_NEUTRAL = new Color(0x64, 0x74, 0x8B);
    private static final Color TABLE_HEADER_BG = new Color(0xF1, 0xF5, 0xF9);
    private static final Color TABLE_SELECTION_BG = new Color(0xDB, 0xEA, 0xFE);

    private JTextField txtFullName;
    private JTextField txtPhone;
    private JTextField txtPoints;
    private JTextField txtSearch;

    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDelete;
    private JButton btnRefresh;

    private JLabel lblTotalCount;
    private JTable customerTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final List<Customer> loadedCustomers = new ArrayList<>();
    private boolean sqlFiltered = false;

    public CustomerPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(BG_MAIN);
        setBorder(new EmptyBorder(4, 4, 4, 4));

        add(createTopSection(), BorderLayout.NORTH);
        add(createTableCard(), BorderLayout.CENTER);

        reloadData();
        bindEvents();
    }

    /**
     * Tạo phần trên gồm tiêu đề màn hình, form nhập thông tin và thanh tìm kiếm + nút thao tác.
     */
    private JPanel createTopSection() {
        JPanel topWrapper = new JPanel();
        topWrapper.setLayout(new BoxLayout(topWrapper, BoxLayout.Y_AXIS));
        topWrapper.setOpaque(false);

        // Card chứa form nhập liệu và thanh công cụ
        JPanel formCard = createCardPanel(new BorderLayout(0, 14));

        // Tiêu đề card
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLbl = new JLabel("Thông tin Khách hàng thành viên");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLbl.setForeground(TEXT_PRIMARY);

        JLabel subtitleLbl = new JLabel("Thêm mới, cập nhật điểm tích lũy hoặc tìm kiếm nhanh theo họ tên / số điện thoại");
        subtitleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLbl.setForeground(TEXT_SECONDARY);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        titleBox.add(titleLbl);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitleLbl);
        headerPanel.add(titleBox, BorderLayout.WEST);

        formCard.add(headerPanel, BorderLayout.NORTH);

        // Form nhập 3 trường: Họ tên, Số điện thoại, Điểm tích lũy
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtFullName = createStyledTextField("Nhập họ và tên khách hàng...");
        txtPhone = createStyledTextField("Ví dụ: 0912345678");
        txtPoints = createStyledTextField("0");

        // Cột 1: Họ tên
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.42;
        fieldsPanel.add(createFieldGroup("Họ tên *", txtFullName), gbc);

        // Cột 2: Số điện thoại
        gbc.gridx = 1;
        gbc.weightx = 0.34;
        fieldsPanel.add(createFieldGroup("Số điện thoại *", txtPhone), gbc);

        // Cột 3: Điểm tích lũy
        gbc.gridx = 2;
        gbc.weightx = 0.24;
        fieldsPanel.add(createFieldGroup("Điểm tích lũy", txtPoints), gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        // Thanh dưới form: Ô tìm kiếm bên trái + 4 nút chức năng bên phải
        JPanel actionBar = new JPanel(new BorderLayout(16, 8));
        actionBar.setOpaque(false);
        actionBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(12, 0, 0, 0)
        ));

        JPanel searchBox = new JPanel(new BorderLayout(8, 0));
        searchBox.setOpaque(false);
        JLabel lblSearch = new JLabel("Tìm kiếm:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSearch.setForeground(TEXT_PRIMARY);

        txtSearch = createStyledTextField("Nhập SĐT hoặc họ tên để lọc...");
        txtSearch.setPreferredSize(new Dimension(280, 36));

        searchBox.add(lblSearch, BorderLayout.WEST);
        searchBox.add(txtSearch, BorderLayout.CENTER);

        JPanel buttonGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonGroup.setOpaque(false);

        btnAdd = createActionButton("Thêm", BTN_PRIMARY);
        btnEdit = createActionButton("Sửa", BTN_WARNING);
        btnDelete = createActionButton("Xóa", BTN_DANGER);
        btnRefresh = createActionButton("Làm mới", BTN_NEUTRAL);

        buttonGroup.add(btnAdd);
        buttonGroup.add(btnEdit);
        buttonGroup.add(btnDelete);
        buttonGroup.add(btnRefresh);

        actionBar.add(searchBox, BorderLayout.WEST);
        actionBar.add(buttonGroup, BorderLayout.EAST);

        formCard.add(actionBar, BorderLayout.SOUTH);
        topWrapper.add(formCard);

        return topWrapper;
    }

    /**
     * Tạo card chứa bảng danh sách khách hàng thành viên.
     */
    private JPanel createTableCard() {
        JPanel tableCard = createCardPanel(new BorderLayout(0, 12));

        JPanel tableHeaderBar = new JPanel(new BorderLayout());
        tableHeaderBar.setOpaque(false);

        JLabel listTitle = new JLabel("Danh sách Khách hàng thành viên");
        listTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        listTitle.setForeground(TEXT_PRIMARY);

        lblTotalCount = new JLabel("Tổng: 5 khách hàng");
        lblTotalCount.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTotalCount.setForeground(TEXT_SECONDARY);

        tableHeaderBar.add(listTitle, BorderLayout.WEST);
        tableHeaderBar.add(lblTotalCount, BorderLayout.EAST);

        String[] columns = {"Mã KH", "Họ và tên", "Số điện thoại", "Điểm tích lũy", "Hạng thành viên"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) {
                    return Integer.class;
                }
                return String.class;
            }
        };

        customerTable = new JTable(tableModel);
        customerTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        customerTable.setRowHeight(36);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.setShowVerticalLines(false);
        customerTable.setGridColor(BORDER_COLOR);
        customerTable.setSelectionBackground(TABLE_SELECTION_BG);
        customerTable.setSelectionForeground(TEXT_PRIMARY);
        customerTable.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = customerTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);

        // Căn chỉnh cột cho gọn đẹp
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        customerTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        customerTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        customerTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        rightRenderer.setBorder(new EmptyBorder(0, 0, 0, 12));
        customerTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        customerTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        customerTable.getColumnModel().getColumn(1).setPreferredWidth(240);
        customerTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        customerTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        customerTable.getColumnModel().getColumn(4).setPreferredWidth(140);

        rowSorter = new TableRowSorter<>(tableModel);
        customerTable.setRowSorter(rowSorter);

        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        tableCard.add(tableHeaderBar, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        return tableCard;
    }

    /**
     * Tải toàn bộ khách hàng thành viên từ SQL Server (dbo.Customers).
     */
    public void reloadData() {
        sqlFiltered = false;
        loadCustomersFromList(() -> customerDAO.getAll());
    }

    private void searchFromDatabase() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            reloadData();
            return;
        }
        sqlFiltered = true;
        loadCustomersFromList(() -> customerDAO.search(keyword));
    }

    @FunctionalInterface
    private interface CustomerLoader {
        List<Customer> load() throws Exception;
    }

    private void loadCustomersFromList(CustomerLoader loader) {
        loadedCustomers.clear();
        tableModel.setRowCount(0);
        try {
            List<Customer> list = loader.load();
            loadedCustomers.addAll(list);
            for (Customer c : list) {
                String code = String.format("KH%03d", c.getCustomerId());
                tableModel.addRow(new Object[]{code, c.getFullName(), c.getPhone(), c.getPoints(), resolveTier(c.getPoints())});
            }
            if (!sqlFiltered) {
                applySearchFilter();
            } else {
                rowSorter.setRowFilter(null);
            }
        } catch (Exception ex) {
            lblTotalCount.setText("Lỗi kết nối SQL Server");
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể tải danh sách khách hàng từ SQL Server:\n" + ex.getMessage(),
                    "Lỗi SQL",
                    JOptionPane.ERROR_MESSAGE
            );
        }
        updateTotalCountLabel();
    }

    private void bindEvents() {
        // Chọn dòng trên bảng -> đổ dữ liệu lên form
        customerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });

        // Nhấn Enter trong ô tìm kiếm -> truy vấn trực tiếp SQL Server qua CustomerDAO.search()
        txtSearch.addActionListener(e -> searchFromDatabase());

        // Lọc dữ liệu trực tiếp khi gõ vào ô tìm kiếm
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!sqlFiltered) {
                    applySearchFilter();
                }
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if (sqlFiltered && txtSearch.getText().trim().isEmpty()) {
                    reloadData();
                } else if (!sqlFiltered) {
                    applySearchFilter();
                }
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                if (!sqlFiltered) {
                    applySearchFilter();
                }
            }
        });

        btnAdd.addActionListener(e -> handleAddCustomer());
        btnEdit.addActionListener(e -> handleEditCustomer());
        btnDelete.addActionListener(e -> handleDeleteCustomer());
        btnRefresh.addActionListener(e -> handleRefresh());
    }

    private void fillFormFromSelectedRow() {
        int viewRow = customerTable.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = customerTable.convertRowIndexToModel(viewRow);
        txtFullName.setText(String.valueOf(tableModel.getValueAt(modelRow, 1)));
        txtPhone.setText(String.valueOf(tableModel.getValueAt(modelRow, 2)));
        txtPoints.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
    }

    private void handleAddCustomer() {
        CustomerInput input = validateInput();
        if (input == null) {
            return;
        }

        try {
            if (customerDAO.existsByPhone(input.phone, null)) {
                showWarning("Số điện thoại này đã tồn tại trong CSDL!");
                txtPhone.requestFocus();
                return;
            }

            Customer inserted = customerDAO.insert(new Customer(0, input.fullName, input.phone, input.points));
            String code = String.format("KH%03d", inserted.getCustomerId());
            clearFormFields();
            reloadData();
            JOptionPane.showMessageDialog(this, "Đã thêm khách hàng " + input.fullName + " (" + code + ").",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showWarning(ex.getMessage());
            txtPhone.requestFocus();
        } catch (java.sql.SQLException ex) {
            if (ex.getErrorCode() == 2627 || ex.getErrorCode() == 2601) {
                showWarning("Số điện thoại này đã tồn tại trong CSDL!");
                txtPhone.requestFocus();
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi thêm khách hàng: " + ex.getMessage(),
                        "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm khách hàng: " + ex.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleEditCustomer() {
        int viewRow = customerTable.getSelectedRow();
        if (viewRow < 0) {
            showWarning("Vui lòng chọn một khách hàng trong bảng để sửa.");
            return;
        }

        CustomerInput input = validateInput();
        if (input == null) {
            return;
        }

        Customer selected = findSelectedCustomer(viewRow);
        if (selected == null) {
            return;
        }

        try {
            if (customerDAO.existsByPhone(input.phone, selected.getCustomerId())) {
                showWarning("Số điện thoại này đang thuộc về khách hàng khác!");
                txtPhone.requestFocus();
                return;
            }

            selected.setFullName(input.fullName);
            selected.setPhone(input.phone);
            selected.setPoints(input.points);
            customerDAO.update(selected);
            reloadData();
            JOptionPane.showMessageDialog(this, "Đã cập nhật thông tin khách hàng.",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showWarning(ex.getMessage());
            txtPhone.requestFocus();
        } catch (java.sql.SQLException ex) {
            if (ex.getErrorCode() == 2627 || ex.getErrorCode() == 2601) {
                showWarning("Số điện thoại này đang thuộc về khách hàng khác!");
                txtPhone.requestFocus();
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi cập nhật khách hàng: " + ex.getMessage(),
                        "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật khách hàng: " + ex.getMessage(),
                    "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteCustomer() {
        int viewRow = customerTable.getSelectedRow();
        if (viewRow < 0) {
            showWarning("Vui lòng chọn một khách hàng trong bảng để xóa.");
            return;
        }

        Customer selected = findSelectedCustomer(viewRow);
        if (selected == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa khách hàng \"" + selected.getFullName() + "\"?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                customerDAO.delete(selected.getCustomerId());
                clearFormFields();
                reloadData();
            } catch (java.sql.SQLException ex) {
                if (ex.getErrorCode() == 547) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Không thể xóa khách hàng \"" + selected.getFullName() + "\" vì đã có vé giao dịch trong hệ thống.",
                            "Ràng buộc dữ liệu",
                            JOptionPane.WARNING_MESSAGE
                    );
                } else {
                    JOptionPane.showMessageDialog(this, "Lỗi xóa khách hàng: " + ex.getMessage(),
                            "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi xóa khách hàng: " + ex.getMessage(),
                        "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Customer findSelectedCustomer(int viewRow) {
        int modelRow = customerTable.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= tableModel.getRowCount()) {
            return null;
        }
        String code = String.valueOf(tableModel.getValueAt(modelRow, 0));
        if (code.startsWith("KH")) {
            try {
                int id = Integer.parseInt(code.substring(2));
                for (Customer c : loadedCustomers) {
                    if (c.getCustomerId() == id) {
                        return c;
                    }
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return modelRow < loadedCustomers.size() ? loadedCustomers.get(modelRow) : null;
    }

    private void handleRefresh() {
        clearFormFields();
        txtSearch.setText("");
        rowSorter.setRowFilter(null);
        customerTable.clearSelection();
        reloadData();
    }

    private void applySearchFilter() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                    String name = String.valueOf(entry.getValue(1)).toLowerCase();
                    String phone = String.valueOf(entry.getValue(2)).toLowerCase();
                    return name.contains(keyword) || phone.contains(keyword);
                }
            });
        }
        updateTotalCountLabel();
    }

    /**
     * Kiểm tra hợp lệ họ tên khách hàng (không rỗng, tối đa 100 ký tự).
     */
    public static String validateFullName(String rawName) {
        String fullName = rawName == null ? "" : rawName.trim();
        if (fullName.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập họ tên khách hàng.");
        }
        if (fullName.length() > 100) {
            throw new IllegalArgumentException("Họ tên khách hàng không được vượt quá 100 ký tự.");
        }
        return fullName;
    }

    /**
     * Kiểm tra hợp lệ số điện thoại (đúng 10 chữ số 0-9, bắt đầu bằng số 0).
     */
    public static String validatePhone(String rawPhone) {
        String phone = rawPhone == null ? "" : rawPhone.trim();
        if (!phone.matches("0\\d{9}")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm đúng 10 chữ số (0-9) và bắt đầu bằng số 0.");
        }
        return phone;
    }

    /**
     * Chuyển đổi chuỗi điểm tích lũy thành số nguyên không âm.
     */
    public static int parsePoints(String rawPoints) {
        String pointsText = rawPoints == null ? "" : rawPoints.trim();
        if (pointsText.isEmpty()) {
            return 0;
        }
        try {
            int points = Integer.parseInt(pointsText);
            if (points < 0) {
                throw new IllegalArgumentException("Điểm tích lũy không được âm.");
            }
            return points;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Điểm tích lũy phải là số nguyên hợp lệ.");
        }
    }

    private CustomerInput validateInput() {
        String fullName;
        try {
            fullName = validateFullName(txtFullName.getText());
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
            txtFullName.requestFocus();
            return null;
        }

        String phone;
        try {
            phone = validatePhone(txtPhone.getText());
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
            txtPhone.requestFocus();
            return null;
        }

        int points;
        try {
            points = parsePoints(txtPoints.getText());
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
            txtPoints.requestFocus();
            return null;
        }

        return new CustomerInput(fullName, phone, points);
    }

    private void clearFormFields() {
        txtFullName.setText("");
        txtPhone.setText("");
        txtPoints.setText("0");
        customerTable.clearSelection();
    }

    private void updateTotalCountLabel() {
        int visible = customerTable.getRowCount();
        int total = tableModel.getRowCount();
        if (visible == total) {
            lblTotalCount.setText("Tổng: " + total + " khách hàng");
        } else {
            lblTotalCount.setText("Hiển thị: " + visible + " / " + total + " khách hàng");
        }
    }

    private static String resolveTier(int points) {
        if (points >= 2000) {
            return "Kim cương";
        }
        if (points >= 1200) {
            return "Vàng";
        }
        if (points >= 600) {
            return "Bạc";
        }
        return "Thành viên";
    }

    private JPanel createCardPanel(BorderLayout layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(16, 18, 16, 18)
        ));
        return panel;
    }

    private JPanel createFieldGroup(String labelText, JTextField field) {
        JPanel group = new JPanel(new BorderLayout(0, 6));
        group.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_PRIMARY);

        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(180, 36));
        field.putClientProperty("JTextField.placeholderText", placeholder);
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
        button.setPreferredSize(new Dimension(96, 36));
        return button;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.WARNING_MESSAGE);
    }

    private static final class CustomerInput {
        final String fullName;
        final String phone;
        final int points;

        CustomerInput(String fullName, String phone, int points) {
            this.fullName = fullName;
            this.phone = phone;
            this.points = points;
        }
    }

    /**
     * Hàm main chạy thử độc lập CustomerPanel với FlatLightLaf.
     */
    public static void main(String[] args) {
        ThemeConfig.apply();

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("JV-10 · Quản lý Khách hàng thành viên (SQL Server)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(980, 650);
            frame.setMinimumSize(new Dimension(880, 560));
            frame.setLocationRelativeTo(null);

            JPanel wrapper = new JPanel(new BorderLayout());
            wrapper.setBackground(BG_MAIN);
            wrapper.setBorder(new EmptyBorder(14, 14, 14, 14));
            wrapper.add(new CustomerPanel(), BorderLayout.CENTER);

            frame.setContentPane(wrapper);
            frame.setVisible(true);
        });
    }
}
