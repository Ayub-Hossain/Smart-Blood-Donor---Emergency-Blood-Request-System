package ui;

import model.Notification;
import model.Notification.NotificationType;
import model.User;
import service.NotificationService;
import service.ServiceException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * NotificationPanel – In-app notification center.
 *
 * Features:
 *   • Lists all notifications for the current user
 *   • Color-coded by type (INFO, WARNING, URGENT, SUCCESS)
 *   • Mark as read / Mark all as read
 *   • Delete individual notifications
 *   • Unread count badge
 */
public class NotificationPanel extends JPanel {

    private final User                currentUser;
    private final NotificationService notifService = new NotificationService();

    private JPanel listPanel;
    private JLabel lblCount;

    public NotificationPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_SURFACE);
        setBorder(new EmptyBorder(28, 28, 28, 28));
        buildUI();
    }

    // ---------------------------------------------------------------
    //  UI
    // ---------------------------------------------------------------

    private void buildUI() {
        add(buildHeader(), BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(UIConstants.BG_SURFACE);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UIConstants.BG_SURFACE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.BG_SURFACE);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(UIConstants.BG_SURFACE);

        JLabel title = new JLabel("🔔  Notifications");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(title);

        lblCount = new JLabel("Loading...");
        lblCount.setFont(UIConstants.FONT_BODY);
        lblCount.setForeground(UIConstants.TEXT_SECONDARY);
        lblCount.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(lblCount);

        header.add(left, BorderLayout.WEST);

        // Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(UIConstants.BG_SURFACE);

        JButton btnMarkAll = makeOutlineBtn("✓ Mark All Read");
        btnMarkAll.addActionListener(e -> markAllRead());
        actions.add(btnMarkAll);

        JButton btnRefresh = makeOutlineBtn("↺ Refresh");
        btnRefresh.addActionListener(e -> refresh());
        actions.add(btnRefresh);

        header.add(actions, BorderLayout.EAST);
        return header;
    }

    // ---------------------------------------------------------------
    //  Build notification cards
    // ---------------------------------------------------------------

    private JPanel buildNotificationCard(Notification n) {
        Color typeColor = switch (n.getType()) {
            case URGENT  -> UIConstants.DANGER;
            case WARNING -> UIConstants.WARNING;
            case SUCCESS -> UIConstants.SUCCESS;
            default      -> UIConstants.INFO;
        };

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = n.isRead() ? UIConstants.BG_CARD : UIConstants.withAlpha(typeColor, 15);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                // Left accent bar
                g2.setColor(typeColor);
                g2.fillRoundRect(0, 0, 4, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        card.setLayout(new BorderLayout(10, 0));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(n.isRead() ? UIConstants.BORDER : typeColor, 1),
            new EmptyBorder(12, 16, 12, 16)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel titleLbl = new JLabel(n.getTitle());
        titleLbl.setFont(n.isRead() ? UIConstants.FONT_BODY : UIConstants.FONT_SUBHEAD);
        titleLbl.setForeground(n.isRead() ? UIConstants.TEXT_SECONDARY : UIConstants.TEXT_PRIMARY);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(titleLbl);

        JLabel msgLbl = new JLabel(n.getMessage());
        msgLbl.setFont(UIConstants.FONT_SMALL);
        msgLbl.setForeground(UIConstants.TEXT_MUTED);
        msgLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(msgLbl);

        if (n.getCreatedAt() != null) {
            JLabel timeLbl = new JLabel(n.getCreatedAt().format(
                DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));
            timeLbl.setFont(UIConstants.FONT_SMALL);
            timeLbl.setForeground(UIConstants.TEXT_MUTED);
            timeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(timeLbl);
        }

        card.add(content, BorderLayout.CENTER);

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);

        if (!n.isRead()) {
            JButton btnRead = makeSmallBtn("✓");
            btnRead.setToolTipText("Mark as read");
            btnRead.addActionListener(e -> {
                try {
                    notifService.markAsRead(n.getId());
                    refresh();
                } catch (ServiceException ex) {
                    showError(ex.getMessage());
                }
            });
            actions.add(btnRead);
        }

        JButton btnDel = makeSmallBtn("✕");
        btnDel.setToolTipText("Delete");
        btnDel.setForeground(UIConstants.DANGER);
        btnDel.addActionListener(e -> {
            try {
                notifService.deleteNotification(n.getId());
                refresh();
            } catch (ServiceException ex) {
                showError(ex.getMessage());
            }
        });
        actions.add(btnDel);

        card.add(actions, BorderLayout.EAST);
        return card;
    }

    // ---------------------------------------------------------------
    //  Actions
    // ---------------------------------------------------------------

    private void markAllRead() {
        try {
            notifService.markAllRead(currentUser.getId());
            refresh();
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    //  Refresh
    // ---------------------------------------------------------------

    public void refresh() {
        listPanel.removeAll();
        try {
            List<Notification> notifications = notifService.getUserNotifications(currentUser.getId());
            int unread = notifService.countUnread(currentUser.getId());

            lblCount.setText(notifications.size() + " notifications, " + unread + " unread");

            if (notifications.isEmpty()) {
                JLabel empty = new JLabel("🔕  No notifications yet.");
                empty.setFont(UIConstants.FONT_BODY);
                empty.setForeground(UIConstants.TEXT_MUTED);
                empty.setBorder(new EmptyBorder(40, 0, 0, 0));
                empty.setAlignmentX(Component.LEFT_ALIGNMENT);
                listPanel.add(empty);
            } else {
                for (Notification n : notifications) {
                    listPanel.add(buildNotificationCard(n));
                    listPanel.add(Box.createVerticalStrut(8));
                }
            }
        } catch (ServiceException e) {
            lblCount.setText("Failed to load notifications.");
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    // ---------------------------------------------------------------
    //  Helpers
    // ---------------------------------------------------------------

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

    private JButton makeSmallBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_SMALL);
        btn.setForeground(UIConstants.TEXT_SECONDARY);
        btn.setBackground(UIConstants.BG_CARD);
        btn.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
