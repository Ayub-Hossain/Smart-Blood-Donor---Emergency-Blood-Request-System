package ui;

import model.User;
import service.UserService;
import service.ServiceException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * AdminUsersPanel – Admin-only panel to view and manage all system users.
 *
 * Features:
 *   • List all users with roles and status
 *   • Toggle active / inactive status
 *   • Edit user details
 *   • Delete user (with safeguard against self-deletion)
 */
public class AdminUsersPanel extends JPanel {

    private final User        currentUser;
    private final UserService userService = new UserService();

    private JTable            table;
    private DefaultTableModel tableModel;

    private static final String[] COLUMNS =
        {"ID", "Username", "Full Name", "Email", "Phone", "Role", "Active", "Created"};

    public AdminUsersPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(0, 0));
        setBackground(UIConstants.BG_SURFACE);
        setBorder(new EmptyBorder(28, 28, 28, 28));
        buildUI();
        refresh();
    }

    // ---------------------------------------------------------------
    //  UI
    // ---------------------------------------------------------------

    private void buildUI() {
        add(buildHeader(),  BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.BG_SURFACE);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(UIConstants.BG_SURFACE);

        JLabel title = new JLabel("👥  User Management");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(title);

        JLabel sub = new JLabel("Manage all registered system users.");
        sub.setFont(UIConstants.FONT_BODY);
        sub.setForeground(UIConstants.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(sub);

        header.add(titlePanel, BorderLayout.WEST);
        return header;
    }

    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        int[] widths = {40, 110, 150, 180, 110, 70, 70, 130};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Role renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                if ("admin".equalsIgnoreCase(String.valueOf(val))) {
                    setForeground(UIConstants.ACCENT_RED);
                    setText("Admin");
                } else {
                    setForeground(UIConstants.INFO);
                    setText("User");
                }
                return this;
            }
        });

        // Active status renderer
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                boolean active = val != null && (boolean) val;
                setText(active ? "● Active" : "● Inactive");
                setForeground(active ? UIConstants.SUCCESS : UIConstants.DANGER);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UIConstants.BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER, 1));
        return scroll;
    }

    private JPanel buildActions() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setBackground(UIConstants.BG_SURFACE);
        panel.setBorder(new EmptyBorder(14, 0, 0, 0));

        JButton btnEdit       = outlineBtn("✏ Edit User");
        JButton btnToggle     = outlineBtn("⏯ Toggle Active");
        JButton btnDelete     = dangerBtn("🗑 Delete");
        JButton btnRefresh    = outlineBtn("↺ Refresh");
        JButton btnPromote    = outlineBtn("⬆ Toggle Role");

        btnEdit.addActionListener(e    -> editSelected());
        btnToggle.addActionListener(e  -> toggleActive());
        btnDelete.addActionListener(e  -> deleteSelected());
        btnRefresh.addActionListener(e -> refresh());
        btnPromote.addActionListener(e -> toggleRole());

        panel.add(btnEdit);
        panel.add(btnToggle);
        panel.add(btnPromote);
        panel.add(btnDelete);
        panel.add(btnRefresh);
        return panel;
    }

    // ---------------------------------------------------------------
    //  Actions
    // ---------------------------------------------------------------

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showInfo("Select a user to edit."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            User user = userService.findById(id);
            if (user == null) { showError("User not found."); return; }
            showEditDialog(user);
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }

    private void showEditDialog(User user) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Edit User", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(440, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UIConstants.BG_SURFACE);
        form.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel heading = new JLabel("Edit User: @" + user.getUsername());
        heading.setFont(UIConstants.FONT_HEADING);
        heading.setForeground(UIConstants.TEXT_PRIMARY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(heading);
        form.add(Box.createVerticalStrut(20));

        JTextField tfFullName = dialogField(form, "Full Name", user.getFullName());
        JTextField tfEmail    = dialogField(form, "Email", user.getEmail());
        JTextField tfPhone    = dialogField(form, "Phone", user.getPhone() != null ? user.getPhone() : "");

        JLabel roleLbl = new JLabel("Role");
        roleLbl.setFont(UIConstants.FONT_SUBHEAD);
        roleLbl.setForeground(UIConstants.TEXT_SECONDARY);
        roleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(roleLbl);
        form.add(Box.createVerticalStrut(4));
        JComboBox<String> cbRole = new JComboBox<>(new String[]{"user", "admin"});
        cbRole.setSelectedItem(user.getRole());
        cbRole.setBackground(UIConstants.INPUT_BG);
        cbRole.setForeground(UIConstants.INPUT_FG);
        cbRole.setFont(UIConstants.FONT_INPUT);
        cbRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cbRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(cbRole);
        form.add(Box.createVerticalStrut(16));

        JLabel lblErr = new JLabel(" ");
        lblErr.setFont(UIConstants.FONT_SMALL);
        lblErr.setForeground(UIConstants.DANGER);
        lblErr.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblErr);

        JButton btnSave = LoginFrame.makeAccentButton("Save Changes");
        btnSave.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSave.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnSave.addActionListener(e -> {
            user.setFullName(tfFullName.getText());
            user.setEmail(tfEmail.getText());
            user.setPhone(tfPhone.getText());
            user.setRole((String) cbRole.getSelectedItem());
            try {
                userService.updateUser(user);
                JOptionPane.showMessageDialog(dialog, "User updated.", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refresh();
            } catch (ServiceException ex) {
                lblErr.setText(ex.getMessage());
            }
        });
        form.add(Box.createVerticalStrut(8));
        form.add(btnSave);

        dialog.setContentPane(new JScrollPane(form));
        dialog.setVisible(true);
    }

    private void toggleActive() {
        int row = table.getSelectedRow();
        if (row < 0) { showInfo("Select a user."); return; }
        int    id     = (int)     tableModel.getValueAt(row, 0);
        boolean active = (boolean) tableModel.getValueAt(row, 6);
        try {
            User user = userService.findById(id);
            if (user == null) return;
            user.setActive(!active);
            userService.updateUser(user);
            refresh();
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }

    private void toggleRole() {
        int row = table.getSelectedRow();
        if (row < 0) { showInfo("Select a user."); return; }
        int    id   = (int)    tableModel.getValueAt(row, 0);
        String role = (String) tableModel.getValueAt(row, 5);
        if (id == currentUser.getId()) { showError("Cannot change your own role."); return; }
        String newRole = "admin".equalsIgnoreCase(role) ? "user" : "admin";
        int choice = JOptionPane.showConfirmDialog(this,
                "Change role to '" + newRole + "'?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                User user = userService.findById(id);
                if (user == null) return;
                user.setRole(newRole);
                userService.updateUser(user);
                refresh();
            } catch (ServiceException e) {
                showError(e.getMessage());
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showInfo("Select a user to delete."); return; }
        int    id   = (int)    tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        if (id == currentUser.getId()) { showError("You cannot delete your own account."); return; }
        int choice = JOptionPane.showConfirmDialog(this,
            "Permanently delete user \"" + name + "\"? This cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                userService.deleteUser(id, currentUser.getId());
                refresh();
            } catch (ServiceException e) {
                showError(e.getMessage());
            }
        }
    }

    // ---------------------------------------------------------------
    //  Data refresh
    // ---------------------------------------------------------------

    public void refresh() {
        try {
            List<User> users = userService.getAllUsers();
            tableModel.setRowCount(0);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
            for (User u : users) {
                tableModel.addRow(new Object[]{
                    u.getId(),
                    u.getUsername(),
                    u.getFullName(),
                    u.getEmail(),
                    u.getPhone() != null ? u.getPhone() : "—",
                    u.getRole(),
                    u.isActive(),
                    u.getCreatedAt() != null ? u.getCreatedAt().format(fmt) : "—"
                });
            }
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    //  Helpers
    // ---------------------------------------------------------------

    private void styleTable(JTable t) {
        t.setBackground(UIConstants.BG_CARD);
        t.setForeground(UIConstants.TEXT_PRIMARY);
        t.setFont(UIConstants.FONT_TABLE);
        t.setRowHeight(34);
        t.setGridColor(UIConstants.BORDER);
        t.setSelectionBackground(new Color(192, 38, 55, 80));
        t.setSelectionForeground(UIConstants.TEXT_PRIMARY);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);

        JTableHeader hdr = t.getTableHeader();
        hdr.setBackground(UIConstants.BG_DARK);
        hdr.setForeground(UIConstants.TEXT_SECONDARY);
        hdr.setFont(UIConstants.FONT_TABLE_H);
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.BORDER));
    }

    private JTextField dialogField(JPanel form, String label, String value) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_SUBHEAD);
        lbl.setForeground(UIConstants.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lbl);
        form.add(Box.createVerticalStrut(4));
        JTextField tf = new JTextField(value, 22);
        tf.setBackground(UIConstants.INPUT_BG);
        tf.setForeground(UIConstants.INPUT_FG);
        tf.setFont(UIConstants.FONT_INPUT);
        tf.setCaretColor(UIConstants.TEXT_PRIMARY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(tf);
        form.add(Box.createVerticalStrut(12));
        return tf;
    }

    private JButton outlineBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_BUTTON);
        btn.setForeground(UIConstants.TEXT_SECONDARY);
        btn.setBackground(UIConstants.BG_CARD);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton dangerBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_BUTTON);
        btn.setForeground(UIConstants.DANGER);
        btn.setBackground(UIConstants.BG_CARD);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.DANGER, 1),
            BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    private void showInfo(String msg)  { JOptionPane.showMessageDialog(this, msg, "Info",  JOptionPane.INFORMATION_MESSAGE); }
}
