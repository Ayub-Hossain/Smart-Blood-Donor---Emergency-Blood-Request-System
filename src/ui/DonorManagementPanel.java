package ui;

import model.Donor;
import model.User;
import service.DonorService;
import service.ServiceException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * DonorManagementPanel – Full CRUD interface for blood donors.
 *
 * Features:
 *   • Filterable table of all donors
 *   • Search by blood group dropdown OR keyword text
 *   • Add / Edit dialog with form validation
 *   • Delete with confirmation
 *   • Availability toggle
 */
public class DonorManagementPanel extends JPanel {

    private final User         currentUser;
    private final DonorService donorService = new DonorService();

    // Table
    private JTable           table;
    private DefaultTableModel tableModel;

    // Search controls
    private JTextField  tfSearch;
    private JComboBox<String> cbBloodGroup;

    private static final String[] COLUMNS =
        {"ID", "Name", "Blood Group", "Age", "Phone", "Address", "Available", "Last Donated"};

    public DonorManagementPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(0, 0));
        setBackground(UIConstants.BG_SURFACE);
        setBorder(new EmptyBorder(28, 28, 28, 28));
        buildUI();
        refresh();
    }

    // ---------------------------------------------------------------
    //  UI Construction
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

        // Title
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(UIConstants.BG_SURFACE);

        JLabel title = new JLabel("🩸  Donor Management");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(title);

        JLabel sub = new JLabel("Search, add, and manage blood donors.");
        sub.setFont(UIConstants.FONT_BODY);
        sub.setForeground(UIConstants.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(sub);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(buildSearchBar(), BorderLayout.EAST);
        return header;
    }

    private JPanel buildSearchBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bar.setBackground(UIConstants.BG_SURFACE);

        // Keyword search
        tfSearch = styledField("Search by name, phone...", 180);
        tfSearch.addActionListener(e -> doSearch());
        bar.add(tfSearch);

        // Blood group filter
        String[] groups = {"All Groups", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        cbBloodGroup = new JComboBox<>(groups);
        styleCombo(cbBloodGroup);
        cbBloodGroup.addActionListener(e -> doBloodGroupFilter());
        bar.add(cbBloodGroup);

        // Search button
        JButton btnSearch = accentBtn("Search");
        btnSearch.addActionListener(e -> doSearch());
        bar.add(btnSearch);

        return bar;
    }

    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        // Column widths
        int[] widths = {40, 160, 90, 50, 110, 170, 80, 110};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Availability cell renderer (green / red dot)
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setText(val != null && (boolean) val ? "● Available" : "● Unavailable");
                setForeground(val != null && (boolean) val ? UIConstants.SUCCESS : UIConstants.DANGER);
                setHorizontalAlignment(SwingConstants.CENTER);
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

        JButton btnAdd    = accentBtn("+ Add Donor");
        JButton btnEdit   = outlineBtn("✏ Edit");
        JButton btnDelete = dangerBtn("🗑 Delete");
        JButton btnRefresh= outlineBtn("↺ Refresh");

        btnAdd.addActionListener(e    -> showDonorDialog(null));
        btnEdit.addActionListener(e   -> editSelected());
        btnDelete.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e-> refresh());

        panel.add(btnAdd);
        panel.add(btnEdit);
        panel.add(btnDelete);
        panel.add(btnRefresh);
        return panel;
    }

    // ---------------------------------------------------------------
    //  CRUD Actions
    // ---------------------------------------------------------------

    /** Opens the Add/Edit donor dialog. Pass null for a new donor. */
    private void showDonorDialog(Donor existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Donor" : "Add New Donor", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(480, 540);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UIConstants.BG_SURFACE);
        form.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel heading = new JLabel(isEdit ? "Edit Donor" : "Add New Donor");
        heading.setFont(UIConstants.FONT_HEADING);
        heading.setForeground(UIConstants.TEXT_PRIMARY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(heading);
        form.add(Box.createVerticalStrut(20));

        // Form fields
        JTextField   tfName      = dialogField(form, "Full Name *", isEdit ? existing.getFullName()  : "");
        JComboBox<String> cbGroup= dialogCombo(form, "Blood Group *", DonorService.BLOOD_GROUPS,
                                               isEdit ? existing.getBloodGroup() : "A+");
        JTextField   tfAge       = dialogField(form, "Age *",  isEdit ? String.valueOf(existing.getAge()) : "");
        JTextField   tfPhone     = dialogField(form, "Phone *", isEdit ? existing.getPhone() : "");
        JTextField   tfEmail     = dialogField(form, "Email",  isEdit ? (existing.getEmail() != null ? existing.getEmail() : "") : "");
        JTextField   tfAddress   = dialogField(form, "Address", isEdit ? (existing.getAddress() != null ? existing.getAddress() : "") : "");
        JTextField   tfDate      = dialogField(form, "Last Donation Date (YYYY-MM-DD)",
                                              isEdit && existing.getLastDonationDate() != null
                                                  ? existing.getLastDonationDate().toString() : "");
        JCheckBox    chkAvail    = new JCheckBox("Available for donation");
        chkAvail.setFont(UIConstants.FONT_BODY);
        chkAvail.setForeground(UIConstants.TEXT_PRIMARY);
        chkAvail.setBackground(UIConstants.BG_SURFACE);
        chkAvail.setSelected(isEdit ? existing.isAvailable() : true);
        chkAvail.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(chkAvail);
        form.add(Box.createVerticalStrut(16));

        JLabel lblErr = new JLabel(" ");
        lblErr.setFont(UIConstants.FONT_SMALL);
        lblErr.setForeground(UIConstants.DANGER);
        lblErr.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblErr);
        form.add(Box.createVerticalStrut(10));

        JButton btnSave = accentBtn(isEdit ? "Update Donor" : "Add Donor");
        btnSave.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSave.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnSave.addActionListener(e -> {
            try {
                int age = 0;
                try { age = Integer.parseInt(tfAge.getText().trim()); }
                catch (NumberFormatException ex) { throw new ServiceException("Age must be a valid number."); }

                if (isEdit) {
                    existing.setFullName(tfName.getText());
                    existing.setBloodGroup((String) cbGroup.getSelectedItem());
                    existing.setAge(age);
                    existing.setPhone(tfPhone.getText());
                    existing.setEmail(tfEmail.getText());
                    existing.setAddress(tfAddress.getText());
                    existing.setAvailable(chkAvail.isSelected());
                    if (!tfDate.getText().isBlank())
                        existing.setLastDonationDate(LocalDate.parse(tfDate.getText().trim()));
                    donorService.updateDonor(existing);
                    JOptionPane.showMessageDialog(dialog, "Donor updated successfully!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    donorService.addDonor(
                        tfName.getText(), (String) cbGroup.getSelectedItem(),
                        age, tfPhone.getText(), tfEmail.getText(),
                        tfAddress.getText(), tfDate.getText().isBlank() ? null : tfDate.getText(),
                        chkAvail.isSelected(), currentUser.getId()
                    );
                    JOptionPane.showMessageDialog(dialog, "Donor added successfully!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                }
                dialog.dispose();
                refresh();
            } catch (ServiceException ex) {
                lblErr.setText(ex.getMessage());
            }
        });
        form.add(btnSave);

        dialog.setContentPane(new JScrollPane(form));
        dialog.getContentPane().setBackground(UIConstants.BG_SURFACE);
        dialog.setVisible(true);
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showInfo("Select a donor to edit."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            Donor donor = donorService.findById(id);
            if (donor != null) showDonorDialog(donor);
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showInfo("Select a donor to delete."); return; }
        int id   = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int choice = JOptionPane.showConfirmDialog(this,
            "Delete donor \"" + name + "\"? This cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                donorService.deleteDonor(id);
                refresh();
            } catch (ServiceException e) {
                showError(e.getMessage());
            }
        }
    }

    // ---------------------------------------------------------------
    //  Search
    // ---------------------------------------------------------------

    private void doSearch() {
        String keyword = tfSearch.getText().trim();
        try {
            List<Donor> results = donorService.search(keyword);
            populateTable(results);
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }

    private void doBloodGroupFilter() {
        String selected = (String) cbBloodGroup.getSelectedItem();
        try {
            List<Donor> results = donorService.searchByBloodGroup(
                "All Groups".equals(selected) ? null : selected);
            populateTable(results);
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    //  Table population
    // ---------------------------------------------------------------

    public void refresh() {
        try {
            List<Donor> donors = donorService.getAllDonors();
            populateTable(donors);
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }

    private void populateTable(List<Donor> donors) {
        tableModel.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        for (Donor d : donors) {
            tableModel.addRow(new Object[]{
                d.getId(),
                d.getFullName(),
                d.getBloodGroup(),
                d.getAge(),
                d.getPhone(),
                d.getAddress() != null ? d.getAddress() : "",
                d.isAvailable(),
                d.getLastDonationDate() != null ? d.getLastDonationDate().format(fmt) : "—"
            });
        }
    }

    // ---------------------------------------------------------------
    //  Widget helpers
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
        t.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = t.getTableHeader();
        header.setBackground(UIConstants.BG_DARK);
        header.setForeground(UIConstants.TEXT_SECONDARY);
        header.setFont(UIConstants.FONT_TABLE_H);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.BORDER));
    }

    private JTextField styledField(String placeholder, int width) {
        JTextField tf = new JTextField();
        tf.setBackground(UIConstants.INPUT_BG);
        tf.setForeground(UIConstants.INPUT_FG);
        tf.setFont(UIConstants.FONT_INPUT);
        tf.setCaretColor(UIConstants.TEXT_PRIMARY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        tf.setPreferredSize(new Dimension(width, 36));
        return tf;
    }

    private void styleCombo(JComboBox<String> cb) {
        cb.setBackground(UIConstants.INPUT_BG);
        cb.setForeground(UIConstants.INPUT_FG);
        cb.setFont(UIConstants.FONT_INPUT);
        cb.setPreferredSize(new Dimension(120, 36));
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

    private JComboBox<String> dialogCombo(JPanel form, String label,
                                          String[] items, String selected) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_SUBHEAD);
        lbl.setForeground(UIConstants.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lbl);
        form.add(Box.createVerticalStrut(4));

        JComboBox<String> cb = new JComboBox<>(items);
        cb.setSelectedItem(selected);
        cb.setBackground(UIConstants.INPUT_BG);
        cb.setForeground(UIConstants.INPUT_FG);
        cb.setFont(UIConstants.FONT_INPUT);
        cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cb.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(cb);
        form.add(Box.createVerticalStrut(12));
        return cb;
    }

    private JButton accentBtn(String text) {
        return LoginFrame.makeAccentButton(text);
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

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
