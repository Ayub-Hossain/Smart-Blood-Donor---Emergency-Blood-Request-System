package ui;

import model.User;
import service.UserService;
import service.ServiceException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * LoginFrame – The application entry point UI.
 *
 * A professional dark-themed login window with:
 *   • Blood-group icon panel on the left
 *   • Login form on the right (username + password)
 *   • Role-aware navigation to MainFrame
 *   • Link to RegisterFrame
 */
public class LoginFrame extends JFrame {

    private final UserService userService = new UserService();

    // Form fields
    private JTextField     tfUsername;
    private JPasswordField pfPassword;
    private JButton        btnLogin;
    private JLabel         lblError;

    public LoginFrame() {
        setTitle("Smart Blood Donor System – Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);

        // Rounded window shape (Java 6+ on most platforms)
        setShape(new RoundRectangle2D.Double(0, 0, 880, 560, 20, 20));

        buildUI();
    }

    // ---------------------------------------------------------------
    //  UI Construction
    // ---------------------------------------------------------------

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_DARK);
        root.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER, 1));

        root.add(buildLeftPanel(),  BorderLayout.WEST);
        root.add(buildRightPanel(), BorderLayout.CENTER);

        setContentPane(root);
    }

    /** Left decorative panel – brand / blood drop graphic. */
    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradient background
                GradientPaint gp = new GradientPaint(0, 0, UIConstants.ACCENT_DARK,
                        0, getHeight(), UIConstants.BG_DARK);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        panel.setPreferredSize(new Dimension(360, 560));
        panel.setOpaque(true);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(8, 20, 8, 20);

        // Blood drop emoji as large icon
        JLabel iconLabel = new JLabel("🩸", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        panel.add(iconLabel, gbc);

        JLabel title = new JLabel("Smart Blood", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIConstants.TEXT_PRIMARY);
        panel.add(title, gbc);

        JLabel subtitle = new JLabel("Donor System", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        subtitle.setForeground(UIConstants.ACCENT_RED);
        panel.add(subtitle, gbc);

        JLabel tagline = new JLabel("<html><center>Connecting donors with<br>those who need it most.</center></html>",
                SwingConstants.CENTER);
        tagline.setFont(UIConstants.FONT_BODY);
        tagline.setForeground(UIConstants.TEXT_SECONDARY);
        gbc.insets = new Insets(16, 20, 8, 20);
        panel.add(tagline, gbc);

        // Decorative blood group pills
        JPanel pills = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        pills.setOpaque(false);
        for (String bg : new String[]{"A+", "B+", "O+", "AB+"}) {
            JLabel pill = new JLabel(bg, SwingConstants.CENTER);
            pill.setFont(UIConstants.FONT_SUBHEAD);
            pill.setForeground(UIConstants.TEXT_PRIMARY);
            pill.setBackground(new Color(192, 38, 55, 80));
            pill.setOpaque(true);
            pill.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            pills.add(pill);
        }
        gbc.insets = new Insets(20, 20, 8, 20);
        panel.add(pills, gbc);

        return panel;
    }

    /** Right panel – login form. */
    private JPanel buildRightPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(UIConstants.BG_SURFACE);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UIConstants.BG_SURFACE);
        form.setBorder(new EmptyBorder(40, 50, 40, 50));

        // Close button (top right)
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topBar.setBackground(UIConstants.BG_SURFACE);
        JButton btnClose = makeIconButton("✕");
        btnClose.addActionListener(e -> System.exit(0));
        topBar.add(btnClose);
        topBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(topBar);
        form.add(Box.createVerticalStrut(10));

        // Heading
        addFormLabel(form, "Welcome back", UIConstants.FONT_TITLE, UIConstants.TEXT_PRIMARY);
        addFormLabel(form, "Sign in to your account", UIConstants.FONT_BODY, UIConstants.TEXT_SECONDARY);
        form.add(Box.createVerticalStrut(30));

        // Username field
        addFormLabel(form, "Username", UIConstants.FONT_SUBHEAD, UIConstants.TEXT_SECONDARY);
        form.add(Box.createVerticalStrut(6));
        tfUsername = makeTextField("Enter your username");
        tfUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(tfUsername);
        form.add(Box.createVerticalStrut(16));

        // Password field
        addFormLabel(form, "Password", UIConstants.FONT_SUBHEAD, UIConstants.TEXT_SECONDARY);
        form.add(Box.createVerticalStrut(6));
        pfPassword = makePasswordField("Enter your password");
        pfPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(pfPassword);
        form.add(Box.createVerticalStrut(8));

        // Error label
        lblError = new JLabel(" ");
        lblError.setFont(UIConstants.FONT_SMALL);
        lblError.setForeground(UIConstants.DANGER);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblError);
        form.add(Box.createVerticalStrut(20));

        // Login button
        btnLogin = makeAccentButton("Sign In");
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> doLogin());
        form.add(btnLogin);
        form.add(Box.createVerticalStrut(20));

        // Register link
        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        registerRow.setBackground(UIConstants.BG_SURFACE);
        JLabel registerLabel = new JLabel("Don't have an account?  ");
        registerLabel.setFont(UIConstants.FONT_BODY);
        registerLabel.setForeground(UIConstants.TEXT_SECONDARY);
        JButton btnRegister = makeLinkButton("Create one");
        btnRegister.addActionListener(e -> openRegister());
        registerRow.add(registerLabel);
        registerRow.add(btnRegister);
        registerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(registerRow);

        // Default Enter key on password field
        pfPassword.addActionListener(e -> doLogin());
        tfUsername.addActionListener(e -> pfPassword.requestFocusInWindow());

        outer.add(form);
        return outer;
    }

    // ---------------------------------------------------------------
    //  Actions
    // ---------------------------------------------------------------

    private void doLogin() {
        String username = tfUsername.getText().trim();
        String password = new String(pfPassword.getPassword());
        lblError.setText(" ");

        try {
            User user = userService.login(username, password);
            if (user == null) {
                showError("Invalid username or password.");
                pfPassword.setText("");
                return;
            }
            // Success – open main frame
            SwingUtilities.invokeLater(() -> {
                new MainFrame(user).setVisible(true);
                dispose();
            });
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }

    private void openRegister() {
        new RegisterFrame(this).setVisible(true);
        setVisible(false);
    }

    private void showError(String msg) {
        lblError.setText(msg);
        // Shake animation
        final int[] moves = {-6, 6, -4, 4, -2, 2, 0};
        final int[] idx = {0};
        Timer timer = new Timer(40, null);
        timer.addActionListener(e -> {
            if (idx[0] < moves.length) {
                setLocation(getX() + moves[idx[0]], getY());
                idx[0]++;
            } else {
                timer.stop();
            }
        });
        timer.start();
    }

    // ---------------------------------------------------------------
    //  Widget factories
    // ---------------------------------------------------------------

    private JTextField makeTextField(String placeholder) {
        JTextField tf = new JTextField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(UIConstants.TEXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 12, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        styleInput(tf);
        return tf;
    }

    private JPasswordField makePasswordField(String placeholder) {
        JPasswordField pf = new JPasswordField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0 && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(UIConstants.TEXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 12, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        styleInput(pf);
        return pf;
    }

    private void styleInput(JComponent comp) {
        comp.setBackground(UIConstants.INPUT_BG);
        comp.setForeground(UIConstants.INPUT_FG);
        comp.setFont(UIConstants.FONT_INPUT);
        if (comp instanceof javax.swing.text.JTextComponent) {
            ((javax.swing.text.JTextComponent) comp).setCaretColor(UIConstants.TEXT_PRIMARY);
        }
        comp.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        comp.setPreferredSize(new Dimension(340, 44));
        comp.setMaximumSize(new Dimension(340, 44));
    }

    public static JButton makeAccentButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(UIConstants.ACCENT_DARK);
                } else if (getModel().isRollover()) {
                    g2.setColor(UIConstants.ACCENT_HOVER);
                } else {
                    g2.setColor(UIConstants.ACCENT_RED);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(UIConstants.TEXT_PRIMARY);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btn.setFont(UIConstants.FONT_BUTTON);
        btn.setPreferredSize(new Dimension(340, 46));
        btn.setMaximumSize(new Dimension(340, 46));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton makeLinkButton(String text) {
        JButton btn = new JButton("<html><u>" + text + "</u></html>");
        btn.setFont(UIConstants.FONT_BODY);
        btn.setForeground(UIConstants.ACCENT_RED);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder());
        return btn;
    }

    private JButton makeIconButton(String icon) {
        JButton btn = new JButton(icon);
        btn.setFont(UIConstants.FONT_BODY);
        btn.setForeground(UIConstants.TEXT_MUTED);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setForeground(UIConstants.DANGER); }
            public void mouseExited(MouseEvent e)  { btn.setForeground(UIConstants.TEXT_MUTED); }
        });
        return btn;
    }

    private void addFormLabel(JPanel panel, String text, Font font, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(font);
        lbl.setForeground(color);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
    }
}
