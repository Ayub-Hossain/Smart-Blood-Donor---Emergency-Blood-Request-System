











































package ui;


import model.User;
import service.DonorService;
import service.BloodRequestService;
import service.ServiceException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;


import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import model.BloodGroup;
import model.BloodRequest;
import model.BloodRequest;

import java.time.LocalDate;






/**
 * DashboardPanel – Enhanced home overview with animated statistics.
 *
 * Features:
 *   • Animated count-up stat cards (from 0 to target)
 *   • Blood group distribution bar chart (custom painted)
 *   • Live clock display
 *   • Quick tips
 *
 * Java features: Swing Timer for animation, Graphics2D custom painting,
 *                EnumMap, Stream API.
 */
public class DashboardPanel extends JPanel {

    private final User                currentUser;
    private final DashboardNavigation navigation;

    private final DonorService        donorService   = new DonorService();
    private final BloodRequestService requestService = new BloodRequestService();

    // Stat card labels & animation targets
    private JLabel lblTotalDonors;
    private JLabel lblAvailDonors;
    private JLabel lblTotalRequests;
    private JLabel lblPendingRequests;
    private JLabel lblClock;

    private int targetTotal, targetAvail, targetReq, targetPending;

    // Last known values for smoother UX (avoid re-animating if unchanged)
    private int lastTotal = Integer.MIN_VALUE;
    private int lastAvail = Integer.MIN_VALUE;
    private int lastReq = Integer.MIN_VALUE;
    private int lastPending = Integer.MIN_VALUE;

    // Urgent alerts panel labels
    private JLabel lblCriticalRequests;
    private JLabel lblPendingRequestsUrgent;
    private JLabel lblNextRequiredDate;

    // Blood group chart data

    private Map<BloodGroup, Integer> donorDistribution = new EnumMap<>(BloodGroup.class);
    private JPanel chartPanel;

    public DashboardPanel(User user, DashboardNavigation navigation) {
        this.currentUser = user;
        this.navigation = navigation;

        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_SURFACE);
        setBorder(new EmptyBorder(32, 32, 32, 32));
        buildUI();
        startClock();

        
    }


    // ---------------------------------------------------------------
    //  UI Construction
    // ---------------------------------------------------------------

    private void buildUI() {
        add(buildHeader(),    BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setBackground(UIConstants.BG_SURFACE);
        center.add(buildStatCards(), BorderLayout.NORTH);

        JPanel mid = new JPanel(new GridLayout(1, 2, 18, 0));
        mid.setBackground(UIConstants.BG_SURFACE);
        mid.add(buildChartSection());
        mid.add(buildUrgentAlertsSection());

        center.add(mid, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);


        add(buildTips(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIConstants.BG_SURFACE);
        panel.setBorder(new EmptyBorder(0, 0, 24, 0));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(UIConstants.BG_SURFACE);

        JLabel greeting = new JLabel("Welcome back, " + currentUser.getFullName() + " 👋");
        greeting.setFont(UIConstants.FONT_TITLE);
        greeting.setForeground(UIConstants.TEXT_PRIMARY);
        greeting.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(greeting);

        JLabel subtitle = new JLabel("Here's an overview of the blood donor network.");
        subtitle.setFont(UIConstants.FONT_BODY);
        subtitle.setForeground(UIConstants.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(subtitle);
        panel.add(left, BorderLayout.WEST);

        // Clock display
        lblClock = new JLabel("");
        lblClock.setFont(UIConstants.FONT_HEADING);
        lblClock.setForeground(UIConstants.TEXT_MUTED);
        panel.add(lblClock, BorderLayout.EAST);

        return panel;
    }

    private JPanel buildStatCards() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 16, 0));
        grid.setBackground(UIConstants.BG_SURFACE);

        lblTotalDonors    = new JLabel("0");
        lblAvailDonors    = new JLabel("0");
        lblTotalRequests  = new JLabel("0");
        lblPendingRequests= new JLabel("0");

        grid.add(makeStatCard("🩸  Total Donors",      lblTotalDonors,     UIConstants.ACCENT_RED));
        grid.add(makeStatCard("✅  Available Donors",   lblAvailDonors,     UIConstants.SUCCESS));
        grid.add(makeStatCard("📋  Total Requests",     lblTotalRequests,   UIConstants.INFO));
        grid.add(makeStatCard("⏳  Pending Requests",   lblPendingRequests, UIConstants.WARNING));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UIConstants.BG_SURFACE);
        wrapper.add(grid, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel makeStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Card background with subtle gradient
                GradientPaint gp = new GradientPaint(0, 0, UIConstants.BG_CARD,
                    getWidth(), getHeight(), UIConstants.withAlpha(accentColor, 15));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                // Left accent bar
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UIConstants.FONT_SUBHEAD);
        titleLbl.setForeground(UIConstants.TEXT_SECONDARY);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(10));

        valueLabel.setFont(UIConstants.FONT_STAT);
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(valueLabel);

        return card;
    }

    // ---------------------------------------------------------------
    //  Blood Group Distribution Chart
    // ---------------------------------------------------------------

    private JPanel buildChartSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(UIConstants.BG_SURFACE);

        JLabel chartTitle = new JLabel("📊  Blood Group Distribution (Available Donors)");
        chartTitle.setFont(UIConstants.FONT_HEADING);
        chartTitle.setForeground(UIConstants.TEXT_PRIMARY);
        chartTitle.setBorder(new EmptyBorder(8, 0, 12, 0));
        section.add(chartTitle, BorderLayout.NORTH);

        // Chart baseline/max labels will render inside chartPanel paint.

        chartPanel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintChart((Graphics2D) g);
            }
        };
        chartPanel.setBackground(UIConstants.BG_CARD);
        chartPanel.setPreferredSize(new Dimension(0, 180));
        chartPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));
        section.add(chartPanel, BorderLayout.CENTER);

        return section;
    }

    private void paintChart(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = Math.max(1, chartPanel.getWidth() - 40);
        int h = Math.max(1, chartPanel.getHeight() - 50);
        int x = 20;
        int y = 10;

        BloodGroup[] groups = BloodGroup.values();
        int barWidth = Math.max(20, (w - (groups.length - 1) * 8) / groups.length);
        int maxVal = donorDistribution.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        if (maxVal <= 0) maxVal = 1;

        // Baseline + max label
        int baselineY = y + h - 20;
        g2.setColor(UIConstants.withAlpha(UIConstants.TEXT_MUTED, 80));
        g2.drawLine(x, baselineY, x + groups.length * (barWidth + 8) - 8, baselineY);

        g2.setColor(UIConstants.TEXT_MUTED);
        g2.setFont(UIConstants.FONT_CHART);
        String maxLabel = "Max: " + maxVal;
        int twMax = g2.getFontMetrics().stringWidth(maxLabel);
        g2.drawString(maxLabel, x + 2, y + 12 + g2.getFontMetrics().getAscent() / 2);


        for (int i = 0; i < groups.length; i++) {
            int count = donorDistribution.getOrDefault(groups[i], 0);
            int barHeight = (int) ((count / (double) maxVal) * (h - 20));
            if (barHeight < 2 && count > 0) barHeight = 4;

            int bx = x + i * (barWidth + 8);
            int by = y + h - 20 - barHeight;

            // Bar with gradient
            Color barColor = UIConstants.CHART_COLORS[i % UIConstants.CHART_COLORS.length];
            GradientPaint gp = new GradientPaint(bx, by, barColor, bx, by + barHeight,
                UIConstants.withAlpha(barColor, 120));
            g2.setPaint(gp);
            g2.fillRoundRect(bx, by, barWidth, barHeight, 6, 6);

            // Count label above bar (hide only if barHeight is too small)
            g2.setColor(UIConstants.TEXT_PRIMARY);
            g2.setFont(UIConstants.FONT_CHART);
            String countStr = String.valueOf(count);
            int tw = g2.getFontMetrics().stringWidth(countStr);
            if (barHeight > 0) {
                g2.drawString(countStr, bx + (barWidth - tw) / 2, by - 4);
            } else {
                // Keep spacing but don't draw overlapping text
                g2.drawString(countStr, bx + (barWidth - tw) / 2, baselineY - 4);
            }


            // Blood group label below bar
            g2.setColor(UIConstants.TEXT_SECONDARY);
            String label = groups[i].getLabel();
            tw = g2.getFontMetrics().stringWidth(label);
            g2.drawString(label, bx + (barWidth - tw) / 2, y + h - 4);
        }
    }

    // ---------------------------------------------------------------
    //  Tips section
    // ---------------------------------------------------------------

    private JPanel buildTips() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UIConstants.BG_SURFACE);
        panel.setBorder(new EmptyBorder(16, 0, 0, 0));

        JLabel tipHeader = new JLabel("💡  Quick Tips");
        tipHeader.setFont(UIConstants.FONT_SUBHEAD);
        tipHeader.setForeground(UIConstants.TEXT_SECONDARY);
        tipHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(tipHeader);
        panel.add(Box.createVerticalStrut(8));

        String[] tips = {
            "🔍  Use the Donors section to search available donors by blood group.",
            "🆘  Create an emergency blood request from the Blood Requests section.",
            "🩸  Use 'Find Matching Donors' to find compatible donors using ABO/Rh rules.",
            "✏️   Admins can update request status to Fulfilled or Cancelled.",
            "👥  Admins can manage all users from the Manage Users panel."
        };
        for (String tip : tips) {
            JLabel lbl = new JLabel(tip);
            lbl.setFont(UIConstants.FONT_BODY);
            lbl.setForeground(UIConstants.TEXT_MUTED);
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(lbl);
            panel.add(Box.createVerticalStrut(4));
        }
        return panel;
    }

    // ---------------------------------------------------------------
    //  Animated count-up
    // ---------------------------------------------------------------

    private void animateCounter(JLabel label, int target, int lastKnown) {
        // Only animate when value changes.
        if (label == null) return;
        if (lastKnown == target) {
            label.setText(String.valueOf(target));
            return;
        }

        final int frames = UIConstants.ANIM_DURATION / UIConstants.ANIM_FRAME_MS;
        final int[] frame = {0};
        javax.swing.Timer timer = new javax.swing.Timer(UIConstants.ANIM_FRAME_MS, null);
        timer.addActionListener(e -> {

            frame[0]++;
            if (frame[0] >= frames) {
                label.setText(String.valueOf(target));
                timer.stop();
            } else {
                // Ease-out cubic: fast start, slow end
                double progress = (double) frame[0] / frames;
                double eased = 1.0 - Math.pow(1.0 - progress, 3);
                int current = (int) (target * eased);
                label.setText(String.valueOf(current));
            }
        });
        timer.start();
    }


    // ---------------------------------------------------------------
    //  Live clock
    // ---------------------------------------------------------------

    private void startClock() {
        javax.swing.Timer clockTimer = new javax.swing.Timer(1000, e -> {

            String time = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("hh:mm:ss a  ·  dd MMM yyyy"));
            lblClock.setText(time);
        });
        clockTimer.setInitialDelay(0);
        clockTimer.start();
    }

    // ---------------------------------------------------------------
    //  Data refresh
    // ---------------------------------------------------------------

    /** Called by MainFrame whenever this panel becomes visible. */
    public void refresh() {
        try {
            targetTotal   = donorService.countAll();
            targetAvail   = donorService.countAvailable();
            targetReq     = requestService.countAll();
            targetPending = requestService.countPending();

            // Animate counters (only when values change)
            animateCounter(lblTotalDonors,     targetTotal,   lastTotal);
            animateCounter(lblAvailDonors,     targetAvail,   lastAvail);
            animateCounter(lblTotalRequests,   targetReq,     lastReq);
            animateCounter(lblPendingRequests, targetPending,lastPending);

            // update last-known targets
            lastTotal = targetTotal;
            lastAvail = targetAvail;
            lastReq = targetReq;
            lastPending = targetPending;


            // Update chart data
            donorDistribution = donorService.getDonorDistribution();
            if (chartPanel != null) chartPanel.repaint();

        } catch (ServiceException e) {
            lblTotalDonors.setText("–");
            lblAvailDonors.setText("–");
            lblTotalRequests.setText("–");
            lblPendingRequests.setText("–");

            // Reset urgent panel

        }

        // Always refresh urgent panel with latest counts if available.
        refreshUrgentPanel();

        repaint();
    }

    // ---------------------------------------------------------------
    //  Urgent Alerts section
    // ---------------------------------------------------------------

    private JPanel buildUrgentAlertsSection() {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout());

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("⚠️  Urgent Alerts");
        title.setFont(UIConstants.FONT_HEADING);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(10));

        JLabel row1Label = new JLabel("Critical Requests");
        row1Label.setFont(UIConstants.FONT_BODY);
        row1Label.setForeground(UIConstants.TEXT_SECONDARY);
        row1Label.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(row1Label);

        lblCriticalRequests = new JLabel("0");
        lblCriticalRequests.setFont(UIConstants.FONT_STAT);
        lblCriticalRequests.setForeground(UIConstants.DANGER);
        lblCriticalRequests.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(lblCriticalRequests);

        content.add(Box.createVerticalStrut(8));

        JLabel row2Label = new JLabel("Pending Requests");
        row2Label.setFont(UIConstants.FONT_BODY);
        row2Label.setForeground(UIConstants.TEXT_SECONDARY);
        row2Label.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(row2Label);

        lblPendingRequestsUrgent = new JLabel("0");
        lblPendingRequestsUrgent.setFont(UIConstants.FONT_BODY);
        lblPendingRequestsUrgent.setForeground(UIConstants.WARNING);
        lblPendingRequestsUrgent.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(lblPendingRequestsUrgent);

        content.add(Box.createVerticalStrut(10));

        JLabel dateLabel = new JLabel("Next required date");
        dateLabel.setFont(UIConstants.FONT_BODY);
        dateLabel.setForeground(UIConstants.TEXT_SECONDARY);
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(dateLabel);

        lblNextRequiredDate = new JLabel("—");
        lblNextRequiredDate.setFont(UIConstants.FONT_BODY);
        lblNextRequiredDate.setForeground(UIConstants.TEXT_PRIMARY);
        lblNextRequiredDate.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(lblNextRequiredDate);

        content.add(Box.createVerticalGlue());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);

        JButton btnViewRequests = new JButton("View Requests →");
        btnViewRequests.setFont(UIConstants.FONT_BUTTON);
        btnViewRequests.setForeground(UIConstants.TEXT_PRIMARY);
        btnViewRequests.setBackground(UIConstants.ACCENT_RED);
        btnViewRequests.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.ACCENT_HOVER, 1),
            new EmptyBorder(8, 14, 8, 14)
        ));
        btnViewRequests.setFocusPainted(false);
        btnViewRequests.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnViewRequests.addActionListener(e -> {
            if (navigation != null) navigation.navigate(MainFrame.CARD_REQUESTS);
        });
        actions.add(btnViewRequests);

        content.add(actions);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createCardPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                // subtle top glow
                g2.setColor(UIConstants.withAlpha(UIConstants.ACCENT_RED, 20));
                g2.fillRoundRect(0, 0, getWidth(), 38, 12, 12);
                g2.dispose();
            }
        };
    }

    private void refreshUrgentPanel() {

        try {
            int critical = 0;
            // Best-effort: count all pending and critical via full list if no DAO count exists.
            // UI uses labels Critical / Pending. We'll infer from request urgency/status.
            java.util.List<BloodRequest> all = requestService.getAllRequests();


            LocalDateTime nextRequired = null;

            for (BloodRequest r : all) {

                // Critical requests = urgency Critical AND status Pending
                boolean isCritical = "Critical".equals(r.getUrgencyLevel()) && "Pending".equals(r.getStatus());
                if (isCritical) critical++;

                // Pending requests = status Pending
                if ("Pending".equals(r.getStatus())) {
                    // best-effort upcoming required date
                    if (r.getRequiredDate() != null) {
                        LocalDateTime dt = r.getRequiredDate().atStartOfDay();
                        if (nextRequired == null || dt.isBefore(nextRequired)) {
                            nextRequired = dt;
                        }
                    }
                }
            }

            int pendingCount = requestService.countPending();

            lblCriticalRequests.setText(String.valueOf(critical));
            lblPendingRequestsUrgent.setText(String.valueOf(pendingCount));
            if (nextRequired != null) {
                lblNextRequiredDate.setText(nextRequired.format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
            } else {
                lblNextRequiredDate.setText("—");
            }
        } catch (ServiceException e) {
            if (lblCriticalRequests != null) lblCriticalRequests.setText("–");
            if (lblPendingRequestsUrgent != null) lblPendingRequestsUrgent.setText("–");
            if (lblNextRequiredDate != null) lblNextRequiredDate.setText("—");
        }
    }
}

