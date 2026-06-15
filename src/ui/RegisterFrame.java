package ui;

import service.UserService;
import service.ServiceException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * RegisterFrame – New user registration dialog.
 *
 * Opens from LoginFrame; on successful registration returns the user
 * to the login screen.
 */
public class RegisterFrame extends JFrame {

    private final UserService userService  = new UserService();
    private final JFrame      parentFrame;

    private JTextField     tfUsername;
    private JTextField     tfFullName;
    private JTextField     tfEmail;
    private JTextField     tfPhone;
    private JPasswordField pfPassword;
    private JPasswordField pfConfirm;
    private JLabel         lblError;
    private JLabel         lblSuccess;

    public RegisterFrame(JFrame parent) {
        this.parentFrame = parent;
        setTitle("Smart Blood Donor System – Register");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(520, 650);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 520, 650, 20, 20));

        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_SURFACE);
        root.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER, 1));
        root.add(buildForm(), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildForm() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(UIConstants.BG_SURFACE);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UIConstants.BG_SURFACE);
        form.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Top bar with close button
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topBar.setBackground(UIConstants.BG_SURFACE);
        JButton btnClose = makeLinkBtn("✕");
        btnClose.setForeground(UIConstants.TEXT_MUTED);
        btnClose.addActionListener(e -> {
            parentFrame.setVisible(true);
            dispose();
        });
        topBar.add(btnClose);
        topBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(topBar);

        // Heading
        JLabel heading = new JLabel("Create Account");
        heading.setFont(UIConstants.FONT_TITLE);
        heading.setForeground(UIConstants.TEXT_PRIMARY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(heading);

        JLabel sub = new JLabel("Join the blood donor community");
        sub.setFont(UIConstants.FONT_BODY);
        sub.setForeground(UIConstants.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(sub);
        form.add(Box.createVerticalStrut(24));

        // Form rows
        form.add(fieldRow("Full Name *",   tfFullName  = makeField()));
        form.add(Box.createVerticalStrut(12));
        form.add(fieldRow("Username *",    tfUsername  = makeField()));
        form.add(Box.createVerticalStrut(12));
        form.add(fieldRow("Email *",       tfEmail     = makeField()));
        form.add(Box.createVerticalStrut(12));
        form.add(fieldRow("Phone",         tfPhone     = makeField()));
        form.add(Box.createVerticalStrut(12));
        form.add(fieldRow("Password *",    pfPassword  = makePasswordField()));
        form.add(Box.createVerticalStrut(12));
        form.add(fieldRow("Confirm Password *", pfConfirm = makePasswordField()));
        form.add(Box.createVerticalStrut(14));

        // Error / success labels
        lblError = new JLabel(" ");
        lblError.setFont(UIConstants.FONT_SMALL);
        lblError.setForeground(UIConstants.DANGER);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblError);

        lblSuccess = new JLabel(" ");
        lblSuccess.setFont(UIConstants.FONT_SMALL);
        lblSuccess.setForeground(UIConstants.SUCCESS);
        lblSuccess.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblSuccess);
        form.add(Box.createVerticalStrut(14));

        // Register button
        JButton btnRegister = LoginFrame.makeAccentButton("Create Account");
        btnRegister.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRegister.setPreferredSize(new Dimension(440, 46));
        btnRegister.setMaximumSize(new Dimension(440, 46));
        btnRegister.addActionListener(e -> doRegister());
        form.add(btnRegister);
        form.add(Box.createVerticalStrut(16));

        // Back to login
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setBackground(UIConstants.BG_SURFACE);
        JLabel lbl = new JLabel("Already have an account?  ");
        lbl.setFont(UIConstants.FONT_BODY);
        lbl.setForeground(UIConstants.TEXT_SECONDARY);
        JButton back = makeLinkBtn("Sign In");
        back.addActionListener(e -> { parentFrame.setVisible(true); dispose(); });
        row.add(lbl); row.add(back);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(row);

        outer.add(form);
        return outer;
    }

    private void doRegister() {
        lblError.setText(" ");
        lblSuccess.setText(" ");
        String pass    = new String(pfPassword.getPassword());
        String confirm = new String(pfConfirm.getPassword());
        if (!pass.equals(confirm)) {
            lblError.setText("Passwords do not match.");
            return;
        }
        try {
            userService.register(
                tfUsername.getText(), pass,
                tfFullName.getText(), tfEmail.getText(), tfPhone.getText()
            );
            lblSuccess.setText("Account created! You can now sign in.");
            clearForm();
        } catch (ServiceException e) {
            lblError.setText(e.getMessage());
        }
    }

    private void clearForm() {
        tfFullName.setText("");
        tfUsername.setText("");
        tfEmail.setText("");
        tfPhone.setText("");
        pfPassword.setText("");
        pfConfirm.setText("");
    }

    // ---------------------------------------------------------------
    //  Widget helpers
    // ---------------------------------------------------------------

    private JPanel fieldRow(String label, JComponent field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UIConstants.BG_SURFACE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_SUBHEAD);
        lbl.setForeground(UIConstants.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(4));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(field);
        return panel;
    }

    private JTextField makeField() {
        JTextField tf = new JTextField(24);
        tf.setBackground(UIConstants.INPUT_BG);
        tf.setForeground(UIConstants.INPUT_FG);
        tf.setFont(UIConstants.FONT_INPUT);
        tf.setCaretColor(UIConstants.TEXT_PRIMARY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        tf.setPreferredSize(new Dimension(440, 40));
        tf.setMaximumSize(new Dimension(440, 40));
        return tf;
    }

    private JPasswordField makePasswordField() {
        JPasswordField pf = new JPasswordField(24);
        pf.setBackground(UIConstants.INPUT_BG);
        pf.setForeground(UIConstants.INPUT_FG);
        pf.setFont(UIConstants.FONT_INPUT);
        pf.setCaretColor(UIConstants.TEXT_PRIMARY);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        pf.setPreferredSize(new Dimension(440, 40));
        pf.setMaximumSize(new Dimension(440, 40));
        return pf;
    }

    private JButton makeLinkBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_BODY);
        btn.setForeground(UIConstants.ACCENT_RED);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder());
        return btn;
    }
}
