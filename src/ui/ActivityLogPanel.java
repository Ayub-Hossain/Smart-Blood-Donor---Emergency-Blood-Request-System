package ui;

import model.ActivityLog;
import model.User;
import service.ActivityLogService;
import service.ServiceException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ActivityLogPanel – Admin-only audit trail viewer.
 *
 * Displays a chronological log of all system actions:
 * who did what, when, and to which entity.
 *
 * Features:
 *   • Styled table with action-type colour coding
 *   • Entity type badges
 *   • Auto-refresh
 */
public class ActivityLogPanel extends JPanel {

    private final User               currentUser;
    private final ActivityLogService  logService = new ActivityLogService();

    private JTable            table;
    private DefaultTableModel tableModel;
    private JLabel            lblCount;

    private static final String[] COLUMNS =
        {"ID", "User", "Action", "Details", "Entity", "Entity ID", "Time"};

    public ActivityLogPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(0, 0));
        setBackground(UIConstants.BG_SURFACE);
        setBorder(new EmptyBorder(28, 28, 28, 28));
        buildUI();
    }

    // ---------------------------------------------------------------
    //  UI
    // ---------------------------------------------------------------

    private void buildUI() {
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(),  BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.BG_SURFACE);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(UIConstants.BG_SURFACE);

        JLabel title = new JLabel("📜  Activity Log");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(title);

        lblCount = new JLabel("System audit trail – admin only.");
        lblCount.setFont(UIConstants.FONT_BODY);
        lblCount.setForeground(UIConstants.TEXT_SECONDARY);
        lblCount.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(lblCount);

        header.add(left, BorderLayout.WEST);
        return header;
    }

    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        int[] widths = {40, 120, 140, 260, 70, 60, 140};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Action column renderer – colour-coded
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String action = val != null ? val.toString() : "";
                if (action.contains("DELETED")) setForeground(UIConstants.DANGER);
                else if (action.contains("ADDED") || action.contains("CREATED") || action.contains("REGISTER"))
                    setForeground(UIConstants.SUCCESS);
                else if (action.contains("LOGIN")) setForeground(UIConstants.INFO);
                else if (action.contains("UPDATED") || action.contains("CHANGED"))
                    setForeground(UIConstants.WARNING);
                else setForeground(UIConstants.TEXT_PRIMARY);
                return this;
            }
        });

        // Entity type renderer – badge-style
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                String type = val != null ? val.toString() : "";
                if ("donor".equals(type))        setForeground(UIConstants.ACCENT_RED);
                else if ("request".equals(type))  setForeground(UIConstants.WARNING);
                else if ("user".equals(type))     setForeground(UIConstants.INFO);
                else                              setForeground(UIConstants.TEXT_MUTED);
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

        JButton btnRefresh = makeOutlineBtn("↺ Refresh");
        btnRefresh.addActionListener(e -> refresh());
        panel.add(btnRefresh);

        return panel;
    }

    // ---------------------------------------------------------------
    //  Refresh
    // ---------------------------------------------------------------

    public void refresh() {
        try {
            List<ActivityLog> logs = logService.getRecentActivity(200);
            tableModel.setRowCount(0);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            for (ActivityLog log : logs) {
                tableModel.addRow(new Object[]{
                    log.getId(),
                    log.getUserName() != null ? log.getUserName() : "System",
                    log.getAction(),
                    log.getDetails() != null ? log.getDetails() : "—",
                    log.getEntityType() != null ? log.getEntityType() : "—",
                    log.getEntityId() != null ? log.getEntityId() : "—",
                    log.getCreatedAt() != null ? log.getCreatedAt().format(fmt) : "—"
                });
            }
            lblCount.setText(logs.size() + " activity entries loaded.");
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------------------------------------------------------
    //  Helpers
    // ---------------------------------------------------------------

    private void styleTable(JTable t) {
        t.setBackground(UIConstants.BG_CARD);
        t.setForeground(UIConstants.TEXT_PRIMARY);
        t.setFont(UIConstants.FONT_TABLE);
        t.setRowHeight(32);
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

    private JButton makeOutlineBtn(String text) {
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
}
