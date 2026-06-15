package ui;

import model.User;
import service.UserService;
import service.ServiceException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * ProfilePanel – User profile management panel.
 *
 * Features:
 *   • View and edit own profile (name, email, phone)
 *   • Change password dialog
 *   • Avatar with initials
 *   • Account info display
 *
 * Java features: Custom painting, inner anonymous classes.
 */
public class ProfilePanel extends JPanel {

    private final User        currentUser;
    private final UserService userService = new UserService();

    private JTextField tfFullName;
    private JTextField tfEmail;
    private JTextField tfPhone;
    private JLabel     lblError;
    private JLabel     lblSuccess;

    public ProfilePanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_SURFACE);
        setBorder(new EmptyBorder(32, 32, 32, 32));
        buildUI();
    }

    // ---------------------------------------------------------------
    //  UI Construction
    // ---------------------------------------------------------------

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.BG_SURFACE);
        header.setBorder(new EmptyBorder(0, 0, 24, 0));

        JLabel title = new JLabel("👤  My Profile");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Main content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UIConstants.BG_SURFACE);

        // Avatar card
        content.add(buildAvatarCard());
        content.add(Box.createVerticalStrut(24));

        // Info card
        content.add(buildInfoCard());
        content.add(Box.createVerticalStrut(20));

        // Edit form
        content.add(buildEditForm());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UIConstants.BG_SURFACE);
        wrapper.add(content, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UIConstants.BG_SURFACE);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildAvatarCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = UIConstants.verticalGradient(
                    UIConstants.BG_CARD, UIConstants.withAlpha(UIConstants.ACCENT_RED, 15), getHeight());
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        card.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 16));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            new EmptyBorder(10, 16, 10, 16)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Avatar circle with initials
        String initials = getInitials(currentUser.getFullName());
        JPanel avatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.ACCENT_RED);
                g2.fillOval(0, 0, 60, 60);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(initials);
                g2.drawString(initials, (60 - tw) / 2, 60 / 2 + fm.getAscent() / 2 - 2);
                g2.dispose();
            }
            @Override
            public Dimension getPreferredSize() { return new Dimension(60, 60); }
        };
        avatar.setOpaque(false);
        card.add(avatar);

        // Name and role
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel name = new JLabel(currentUser.getFullName());
        name.setFont(UIConstants.FONT_HEADING);
        name.setForeground(UIConstants.TEXT_PRIMARY);
        info.add(name);

        String roleBadge = currentUser.isAdmin() ? "🛡️ Administrator" : "👤 User";
        JLabel role = new JLabel(roleBadge);
        role.setFont(UIConstants.FONT_BODY);
        role.setForeground(currentUser.isAdmin() ? UIConstants.ACCENT_RED : UIConstants.INFO);
        info.add(role);

        card.add(info);
        return card;
    }

    private JPanel buildInfoCard() {
        JPanel card = createCard();
        card.setLayout(new GridLayout(0, 2, 10, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            new EmptyBorder(16, 20, 16, 20)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        addInfoRow(card, "Username", "@" + currentUser.getUsername());
        addInfoRow(card, "Email", currentUser.getEmail());
        addInfoRow(card, "Phone", currentUser.getPhone() != null ? currentUser.getPhone() : "—");
        addInfoRow(card, "Status", currentUser.isActive() ? "✅ Active" : "❌ Inactive");

        return card;
    }

    private void addInfoRow(JPanel panel, String label, String value) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_SUBHEAD);
        lbl.setForeground(UIConstants.TEXT_SECONDARY);
        panel.add(lbl);

        JLabel val = new JLabel(value);
        val.setFont(UIConstants.FONT_BODY);
        val.setForeground(UIConstants.TEXT_PRIMARY);
        panel.add(val);
    }

    private JPanel buildEditForm() {
        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            new EmptyBorder(20, 24, 20, 24)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel("✏️  Edit Profile");
        heading.setFont(UIConstants.FONT_HEADING);
        heading.setForeground(UIConstants.TEXT_PRIMARY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(heading);
        card.add(Box.createVerticalStrut(16));

        tfFullName = addFormField(card, "Full Name", currentUser.getFullName());
        tfEmail    = addFormField(card, "Email", currentUser.getEmail());
        tfPhone    = addFormField(card, "Phone", currentUser.getPhone() != null ? currentUser.getPhone() : "");

        // Feedback labels
        lblError = new JLabel(" ");
        lblError.setFont(UIConstants.FONT_SMALL);
        lblError.setForeground(UIConstants.DANGER);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblError);

        lblSuccess = new JLabel(" ");
        lblSuccess.setFont(UIConstants.FONT_SMALL);
        lblSuccess.setForeground(UIConstants.SUCCESS);
        lblSuccess.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblSuccess);
        card.add(Box.createVerticalStrut(8));

        // Buttons row
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnSave = LoginFrame.makeAccentButton("Save Changes");
        btnSave.addActionListener(e -> saveProfile());
        btnRow.add(btnSave);

        JButton btnPassword = makeOutlineBtn("🔒 Change Password");
        btnPassword.addActionListener(e -> showChangePasswordDialog());
        btnRow.add(btnPassword);

        card.add(btnRow);
        return card;
    }

    // ---------------------------------------------------------------
    //  Actions
    // ---------------------------------------------------------------

    private void saveProfile() {
        lblError.setText(" ");
        lblSuccess.setText(" ");
        try {
            currentUser.setFullName(tfFullName.getText().trim());
            currentUser.setEmail(tfEmail.getText().trim());
            currentUser.setPhone(tfPhone.getText().trim());
            userService.updateUser(currentUser);
            lblSuccess.setText("✅ Profile updated successfully!");
        } catch (ServiceException e) {
            lblError.setText(e.getMessage());
        }
    }

    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
            "Change Password", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(400, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UIConstants.BG_SURFACE);
        form.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel heading = new JLabel("🔒  Change Password");
        heading.setFont(UIConstants.FONT_HEADING);
        heading.setForeground(UIConstants.TEXT_PRIMARY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(heading);
        form.add(Box.createVerticalStrut(20));

        JPasswordField pfOld  = addPasswordField(form, "Current Password");
        JPasswordField pfNew  = addPasswordField(form, "New Password (min 6 chars)");
        JPasswordField pfConf = addPasswordField(form, "Confirm New Password");

        JLabel lblPwdErr = new JLabel(" ");
        lblPwdErr.setFont(UIConstants.FONT_SMALL);
        lblPwdErr.setForeground(UIConstants.DANGER);
        lblPwdErr.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblPwdErr);
        form.add(Box.createVerticalStrut(8));

        JButton btnChange = LoginFrame.makeAccentButton("Change Password");
        btnChange.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnChange.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnChange.addActionListener(e -> {
            String oldPass = new String(pfOld.getPassword());
            String newPass = new String(pfNew.getPassword());
            String confPass = new String(pfConf.getPassword());
            if (!newPass.equals(confPass)) {
                lblPwdErr.setText("New passwords do not match.");
                return;
            }
            try {
                userService.changePassword(currentUser.getId(), oldPass, newPass);
                JOptionPane.showMessageDialog(dialog, "Password changed successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } catch (ServiceException ex) {
                lblPwdErr.setText(ex.getMessage());
            }
        });
        form.add(btnChange);

        dialog.setContentPane(form);
        dialog.setVisible(true);
    }

    // ---------------------------------------------------------------
    //  Helpers
    // ---------------------------------------------------------------

    private JTextField addFormField(JPanel form, String label, String value) {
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

    private JPasswordField addPasswordField(JPanel form, String label) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_SUBHEAD);
        lbl.setForeground(UIConstants.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lbl);
        form.add(Box.createVerticalStrut(4));

        JPasswordField pf = new JPasswordField(22);
        pf.setBackground(UIConstants.INPUT_BG);
        pf.setForeground(UIConstants.INPUT_FG);
        pf.setFont(UIConstants.FONT_INPUT);
        pf.setCaretColor(UIConstants.TEXT_PRIMARY);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        pf.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(pf);
        form.add(Box.createVerticalStrut(12));
        return pf;
    }

    private JPanel createCard() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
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

    private String getInitials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
        }
        return ("" + parts[0].charAt(0)).toUpperCase();
    }

    /** Called by MainFrame when this panel is shown. */
    public void refresh() {
        // Refresh form fields in case profile was updated elsewhere
        if (tfFullName != null) tfFullName.setText(currentUser.getFullName());
        if (tfEmail != null) tfEmail.setText(currentUser.getEmail());
        if (tfPhone != null) tfPhone.setText(currentUser.getPhone() != null ? currentUser.getPhone() : "");
    }
}
