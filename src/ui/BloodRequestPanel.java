package ui;

import model.BloodRequest;
import model.User;
import service.BloodRequestService;
import service.ServiceException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * BloodRequestPanel – UI for managing emergency blood requests.
 *
 * Regular users can:
 *   • Create new requests
 *   • View their own requests
 *
 * Admins can:
 *   • View ALL requests
 *   • Update request status (Pending → Fulfilled / Cancelled)
 *   • Delete requests
 */
public class BloodRequestPanel extends JPanel {

    private final User                currentUser;
    private final BloodRequestService requestService = new BloodRequestService();

    private JTable            table;
    private DefaultTableModel tableModel;
    private JComboBox<String> cbStatusFilter;

    private static final String[] COLUMNS =
        {"ID", "Patient", "Blood Group", "Hospital", "Contact", "Required Date",
         "Urgency", "Status", "Requested By", "Created"};

    public BloodRequestPanel(User user) {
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

        JLabel title = new JLabel("🆘  Blood Requests");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(title);

        JLabel sub = new JLabel(currentUser.isAdmin()
                ? "Manage all emergency blood requests."
                : "View and create emergency blood requests.");
        sub.setFont(UIConstants.FONT_BODY);
        sub.setForeground(UIConstants.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(sub);
        header.add(titlePanel, BorderLayout.WEST);

        // Status filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filterPanel.setBackground(UIConstants.BG_SURFACE);
        JLabel filterLbl = new JLabel("Filter:");
        filterLbl.setFont(UIConstants.FONT_BODY);
        filterLbl.setForeground(UIConstants.TEXT_SECONDARY);
        filterPanel.add(filterLbl);

        String[] filters = {"All", "Pending", "Fulfilled", "Cancelled"};
        cbStatusFilter = new JComboBox<>(filters);
        styleCombo(cbStatusFilter);
        cbStatusFilter.addActionListener(e -> refresh());
        filterPanel.add(cbStatusFilter);
        header.add(filterPanel, BorderLayout.EAST);

        return header;
    }

    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        // Column widths
        int[] widths = {40, 120, 85, 150, 105, 100, 75, 80, 110, 100};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Urgency level renderer
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                if ("Critical".equals(val))     setForeground(UIConstants.DANGER);
                else if ("High".equals(val))    setForeground(UIConstants.WARNING);
                else if ("Medium".equals(val))  setForeground(UIConstants.INFO);
                else                            setForeground(UIConstants.SUCCESS);
                return this;
            }
        });

        // Status renderer
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                if ("Fulfilled".equals(val))     setForeground(UIConstants.SUCCESS);
                else if ("Cancelled".equals(val))setForeground(UIConstants.DANGER);
                else                             setForeground(UIConstants.WARNING);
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

        JButton btnCreate  = accentBtn("+ New Request");
        JButton btnRefresh = outlineBtn("↺ Refresh");
        btnCreate.addActionListener(e  -> showRequestDialog(null));
        btnRefresh.addActionListener(e -> refresh());
        panel.add(btnCreate);
        panel.add(btnRefresh);

        // Admin-only buttons
        if (currentUser.isAdmin()) {
            JButton btnStatus = outlineBtn("✔ Update Status");
            JButton btnDelete = dangerBtn("🗑 Delete");
            btnStatus.addActionListener(e -> updateStatusSelected());
            btnDelete.addActionListener(e -> deleteSelected());
            panel.add(btnStatus);
            panel.add(btnDelete);
        }
        return panel;
    }

    // ---------------------------------------------------------------
    //  CRUD Actions
    // ---------------------------------------------------------------

    private void showRequestDialog(BloodRequest existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Request" : "New Blood Request",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(500, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UIConstants.BG_SURFACE);
        form.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel heading = new JLabel(isEdit ? "Edit Blood Request" : "New Emergency Blood Request");
        heading.setFont(UIConstants.FONT_HEADING);
        heading.setForeground(UIConstants.TEXT_PRIMARY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(heading);
        form.add(Box.createVerticalStrut(20));

        // Fields
        JTextField tfPatient  = dialogField(form, "Patient Name *",
                isEdit ? existing.getPatientName() : "");
        JComboBox<String> cbGroup = dialogCombo(form, "Blood Group *",
                new String[]{"A+","A-","B+","B-","AB+","AB-","O+","O-"},
                isEdit ? existing.getBloodGroup() : "A+");
        JTextField tfHospital = dialogField(form, "Hospital / Location *",
                isEdit ? existing.getHospitalName() : "");
        JTextField tfPhone    = dialogField(form, "Contact Phone *",
                isEdit ? existing.getContactPhone() : "");
        JTextField tfDate     = dialogField(form, "Required Date (YYYY-MM-DD) *",
                isEdit ? existing.getRequiredDate().toString() : LocalDate.now().toString());
        JComboBox<String> cbUrgency = dialogCombo(form, "Urgency Level *",
                BloodRequestService.URGENCIES,
                isEdit ? existing.getUrgencyLevel() : "Medium");

        JLabel notesLbl = new JLabel("Additional Notes");
        notesLbl.setFont(UIConstants.FONT_SUBHEAD);
        notesLbl.setForeground(UIConstants.TEXT_SECONDARY);
        notesLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(notesLbl);
        form.add(Box.createVerticalStrut(4));
        JTextArea taNotes = new JTextArea(isEdit && existing.getNotes() != null ? existing.getNotes() : "", 3, 22);
        taNotes.setBackground(UIConstants.INPUT_BG);
        taNotes.setForeground(UIConstants.INPUT_FG);
        taNotes.setFont(UIConstants.FONT_INPUT);
        taNotes.setCaretColor(UIConstants.TEXT_PRIMARY);
        taNotes.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        taNotes.setLineWrap(true);
        taNotes.setWrapStyleWord(true);
        JScrollPane notesScroll = new JScrollPane(taNotes);
        notesScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        notesScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        form.add(notesScroll);
        form.add(Box.createVerticalStrut(14));

        JLabel lblErr = new JLabel(" ");
        lblErr.setFont(UIConstants.FONT_SMALL);
        lblErr.setForeground(UIConstants.DANGER);
        lblErr.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblErr);
        form.add(Box.createVerticalStrut(8));

        JButton btnSave = accentBtn(isEdit ? "Update Request" : "Submit Request");
        btnSave.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSave.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnSave.addActionListener(e -> {
            try {
                LocalDate date = LocalDate.parse(tfDate.getText().trim());
                if (isEdit) {
                    existing.setPatientName(tfPatient.getText());
                    existing.setBloodGroup((String) cbGroup.getSelectedItem());
                    existing.setHospitalName(tfHospital.getText());
                    existing.setContactPhone(tfPhone.getText());
                    existing.setRequiredDate(date);
                    existing.setUrgencyLevel((String) cbUrgency.getSelectedItem());
                    existing.setNotes(taNotes.getText());
                    requestService.updateRequest(existing);
                } else {
                    requestService.createRequest(
                        tfPatient.getText(), (String) cbGroup.getSelectedItem(),
                        tfHospital.getText(), tfPhone.getText(), date,
                        (String) cbUrgency.getSelectedItem(),
                        taNotes.getText(), currentUser.getId());
                }
                JOptionPane.showMessageDialog(dialog,
                        isEdit ? "Request updated!" : "Request submitted successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refresh();
            } catch (Exception ex) {
                lblErr.setText(ex.getMessage());
            }
        });
        form.add(btnSave);

        JScrollPane scrollPane = new JScrollPane(form);
        scrollPane.getViewport().setBackground(UIConstants.BG_SURFACE);
        dialog.setContentPane(scrollPane);
        dialog.setVisible(true);
    }

    private void updateStatusSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showInfo("Select a request to update."); return; }
        int    id     = (int) tableModel.getValueAt(row, 0);
        String status = (String) JOptionPane.showInputDialog(this,
                "Select new status:", "Update Status",
                JOptionPane.PLAIN_MESSAGE, null,
                BloodRequestService.STATUSES, BloodRequestService.STATUSES[0]);
        if (status != null) {
            try {
                requestService.updateStatus(id, status);
                refresh();
            } catch (ServiceException e) {
                showError(e.getMessage());
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { showInfo("Select a request to delete."); return; }
        int    id      = (int)    tableModel.getValueAt(row, 0);
        String patient = (String) tableModel.getValueAt(row, 1);
        int choice = JOptionPane.showConfirmDialog(this,
            "Delete request for \"" + patient + "\"? This cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                requestService.deleteRequest(id);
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
            List<BloodRequest> list;
            String filter = (String) cbStatusFilter.getSelectedItem();
            if (currentUser.isAdmin()) {
                list = "All".equals(filter)
                        ? requestService.getAllRequests()
                        : requestService.getRequestsByStatus(filter);
            } else {
                list = requestService.getRequestsByUser(currentUser.getId());
            }
            populateTable(list);
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }

    private void populateTable(List<BloodRequest> requests) {
        tableModel.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        for (BloodRequest r : requests) {
            tableModel.addRow(new Object[]{
                r.getId(),
                r.getPatientName(),
                r.getBloodGroup(),
                r.getHospitalName(),
                r.getContactPhone(),
                r.getRequiredDate() != null ? r.getRequiredDate().format(fmt) : "—",
                r.getUrgencyLevel(),
                r.getStatus(),
                r.getRequestedByName() != null ? r.getRequestedByName() : "—",
                r.getCreatedAt() != null ? r.getCreatedAt().format(
                    DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")) : "—"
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
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JTableHeader hdr = t.getTableHeader();
        hdr.setBackground(UIConstants.BG_DARK);
        hdr.setForeground(UIConstants.TEXT_SECONDARY);
        hdr.setFont(UIConstants.FONT_TABLE_H);
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.BORDER));
    }

    private void styleCombo(JComboBox<String> cb) {
        cb.setBackground(UIConstants.INPUT_BG);
        cb.setForeground(UIConstants.INPUT_FG);
        cb.setFont(UIConstants.FONT_INPUT);
        cb.setPreferredSize(new Dimension(130, 36));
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

    private JButton accentBtn(String t) { return LoginFrame.makeAccentButton(t); }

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
