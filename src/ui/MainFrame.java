package ui;

import model.User;
import database.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * MainFrame – The primary application shell after login.
 *
 * Enhanced with:
 *   • Profile, Notifications, and Activity Log panels
 *   • Notification badge on sidebar
 */
public class MainFrame extends JFrame {

    private final User         currentUser;

    private void navigateFromDashboard(String cardName) {
        if (cardLayout == null) return;
        cardLayout.show(contentPanel, cardName);
        // refresh on navigation for responsiveness
        switch (cardName) {
            case CARD_DASHBOARD -> { if (dashboardPanel != null) dashboardPanel.refresh(); }
            case CARD_DONORS    -> { if (donorPanel != null) donorPanel.refresh(); }
            case CARD_REQUESTS  -> { if (requestPanel != null) requestPanel.refresh(); }
            case CARD_PROFILE   -> { if (profilePanel != null) profilePanel.refresh(); }
            case CARD_NOTIFS    -> { if (notificationPanel != null) notificationPanel.refresh(); }
            case CARD_USERS     -> { if (usersPanel != null) usersPanel.refresh(); }
            case CARD_ACTIVITY  -> { if (activityPanel != null) activityPanel.refresh(); }
        }
    }


    // Card names
    public static final String CARD_DASHBOARD = "Dashboard";
    public static final String CARD_DONORS    = "Donors";
    public static final String CARD_REQUESTS  = "Blood Requests";
    public static final String CARD_USERS     = "Manage Users";
    public static final String CARD_PROFILE   = "My Profile";
    public static final String CARD_NOTIFS    = "Notifications";
    public static final String CARD_ACTIVITY  = "Activity Log";

    private JPanel      contentPanel;
    private CardLayout  cardLayout;
    private JButton     activeNavBtn = null;

    // Content panels
    private DashboardPanel        dashboardPanel;
    private DonorManagementPanel  donorPanel;
    private BloodRequestPanel     requestPanel;
    private AdminUsersPanel       usersPanel;
    private ProfilePanel          profilePanel;
    private NotificationPanel     notificationPanel;
    private ActivityLogPanel      activityPanel;

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("Smart Blood Donor & Emergency Request System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1024, 680));

        buildUI();

        // Register shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(DatabaseConnection::closeConnection));
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_DARK);

        root.add(buildContentArea(), BorderLayout.CENTER);
        root.add(buildSidebar(), BorderLayout.WEST);

        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIConstants.BG_DARK);
        sidebar.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UIConstants.BORDER));

        // Brand
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBackground(UIConstants.BG_DARK);
        brand.setBorder(new EmptyBorder(24, 20, 24, 20));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel icon = new JLabel("🩸");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        icon.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(icon);

        JLabel brandName = new JLabel("BloodConnect");
        brandName.setFont(UIConstants.FONT_BRAND);
        brandName.setForeground(UIConstants.TEXT_PRIMARY);
        brandName.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(brandName);

        JLabel roleTag = new JLabel(currentUser.isAdmin() ? "Administrator" : "User Portal");
        roleTag.setFont(UIConstants.FONT_SMALL);
        roleTag.setForeground(UIConstants.ACCENT_RED);
        roleTag.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(roleTag);

        sidebar.add(brand);
        sidebar.add(makeDivider());
        sidebar.add(Box.createVerticalStrut(8));

        // Primary Navigation
        JButton btnDashboard = makeNavButton("📊  Dashboard",   CARD_DASHBOARD);
        JButton btnDonors    = makeNavButton("🩸  Donors",      CARD_DONORS);
        JButton btnRequests  = makeNavButton("🆘  Blood Requests", CARD_REQUESTS);
        
        sidebar.add(btnDashboard);
        sidebar.add(btnDonors);
        sidebar.add(btnRequests);

        sidebar.add(Box.createVerticalStrut(16));
        sidebar.add(makeDivider());
        sidebar.add(Box.createVerticalStrut(8));

        // Secondary / User Navigation
        JButton btnNotifs  = makeNavButton("🔔  Notifications", CARD_NOTIFS);
        JButton btnProfile = makeNavButton("👤  My Profile",    CARD_PROFILE);
        sidebar.add(btnNotifs);
        sidebar.add(btnProfile);

        // Admin Navigation
        if (currentUser.isAdmin()) {
            sidebar.add(Box.createVerticalStrut(16));
            sidebar.add(makeDivider());
            sidebar.add(Box.createVerticalStrut(8));
            
            sidebar.add(makeNavButton("👥  Manage Users", CARD_USERS));
            sidebar.add(makeNavButton("📜  Activity Log", CARD_ACTIVITY));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(makeDivider());
        sidebar.add(buildUserFooter());

        activateNavButton(btnDashboard, CARD_DASHBOARD);
        return sidebar;
    }

    private JPanel buildContentArea() {
        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIConstants.BG_SURFACE);

        dashboardPanel    = new DashboardPanel(currentUser, this::navigateFromDashboard);


        donorPanel        = new DonorManagementPanel(currentUser);
        requestPanel      = new BloodRequestPanel(currentUser);
        profilePanel      = new ProfilePanel(currentUser);
        notificationPanel = new NotificationPanel(currentUser);

        contentPanel.add(dashboardPanel,    CARD_DASHBOARD);
        contentPanel.add(donorPanel,        CARD_DONORS);
        contentPanel.add(requestPanel,      CARD_REQUESTS);
        contentPanel.add(profilePanel,      CARD_PROFILE);
        contentPanel.add(notificationPanel, CARD_NOTIFS);

        if (currentUser.isAdmin()) {
            usersPanel    = new AdminUsersPanel(currentUser);
            activityPanel = new ActivityLogPanel(currentUser);
            contentPanel.add(usersPanel,    CARD_USERS);
            contentPanel.add(activityPanel, CARD_ACTIVITY);
        }

        return contentPanel;
    }

    private JButton makeNavButton(String label, String cardName) {
        JButton btn = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getClientProperty("active") != null) {
                    g2.setColor(UIConstants.SIDEBAR_ACTIVE);
                    g2.fillRoundRect(4, 0, getWidth() - 8, getHeight(), 8, 8);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 12));
                    g2.fillRoundRect(4, 0, getWidth() - 8, getHeight(), 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(UIConstants.FONT_BODY);
        btn.setForeground(UIConstants.TEXT_SECONDARY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 20, 12, 20));
        btn.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 46));
        btn.setMinimumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 46));
        btn.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 46));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addActionListener(e -> activateNavButton(btn, cardName));
        return btn;
    }

    private void activateNavButton(JButton btn, String cardName) {
        if (activeNavBtn != null) {
            activeNavBtn.putClientProperty("active", null);
            activeNavBtn.setForeground(UIConstants.TEXT_SECONDARY);
            activeNavBtn.repaint();
        }
        activeNavBtn = btn;
        btn.putClientProperty("active", true);
        btn.setForeground(UIConstants.TEXT_PRIMARY);
        btn.repaint();

        cardLayout.show(contentPanel, cardName);

        switch (cardName) {
            case CARD_DASHBOARD -> dashboardPanel.refresh();
            case CARD_DONORS    -> donorPanel.refresh();
            case CARD_REQUESTS  -> requestPanel.refresh();
            case CARD_PROFILE   -> profilePanel.refresh();
            case CARD_NOTIFS    -> notificationPanel.refresh();
            case CARD_USERS     -> { if (usersPanel != null) usersPanel.refresh(); }
            case CARD_ACTIVITY  -> { if (activityPanel != null) activityPanel.refresh(); }
        }
    }

    private JPanel buildUserFooter() {
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(UIConstants.BG_DARK);
        footer.setBorder(new EmptyBorder(12, 20, 20, 20));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel name = new JLabel(currentUser.getFullName());
        name.setFont(UIConstants.FONT_SUBHEAD);
        name.setForeground(UIConstants.TEXT_PRIMARY);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.add(name);

        JLabel uname = new JLabel("@" + currentUser.getUsername());
        uname.setFont(UIConstants.FONT_SMALL);
        uname.setForeground(UIConstants.TEXT_MUTED);
        uname.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.add(uname);

        footer.add(Box.createVerticalStrut(10));

        JButton btnLogout = new JButton("Sign Out");
        btnLogout.setFont(UIConstants.FONT_SMALL);
        btnLogout.setForeground(UIConstants.DANGER);
        btnLogout.setContentAreaFilled(false);
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.setBorder(BorderFactory.createEmptyBorder());
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to sign out?", "Sign Out",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        footer.add(btnLogout);
        return footer;
    }

    private JSeparator makeDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(UIConstants.BORDER);
        sep.setBackground(UIConstants.BORDER);
        sep.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 1));
        return sep;
    }
}
