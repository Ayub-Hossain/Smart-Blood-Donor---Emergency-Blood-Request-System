package main;

import database.DatabaseConnection;
import ui.LoginFrame;

import javax.swing.*;
import java.awt.*;

/**
 * App – Application entry point.
 *
 * Responsibilities:
 *   1. Set FlatLaf / system Look & Feel for native widgets.
 *   2. Enable anti-aliasing for crisp text rendering.
 *   3. Verify the database connection before showing the UI.
 *   4. Launch the LoginFrame on the Swing Event Dispatch Thread (EDT).
 */
public class App {

    public static void main(String[] args) {

        // 1. Enable subpixel text anti-aliasing
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // 2. Apply Look & Feel – use System L&F as a reliable cross-platform default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Override specific colours so our custom painting still dominates
            UIManager.put("Panel.background",      new Color(28, 28, 38));
            UIManager.put("OptionPane.background",  new Color(28, 28, 38));
            UIManager.put("OptionPane.messageForeground", new Color(240, 240, 245));

        } catch (Exception e) {
            // Non-fatal – fall back to default L&F
            System.err.println("[App] Look & Feel not set: " + e.getMessage());
        }

        // 3. Test database connection before launching UI
        try {
            DatabaseConnection.getConnection();
        } catch (RuntimeException e) {
            // Show a friendly startup error if MySQL is not reachable
            JOptionPane.showMessageDialog(null,
                "⚠️  Cannot connect to the database.\n\n" +
                e.getMessage() + "\n\n" +
                "Possible fixes:\n" +
                "- Start MySQL and make sure it is running on localhost:3306.\n" +
                "- Run schema.sql in MySQL to create the blood_donor_system database.\n" +
                "- Open db.properties and replace your_mysql_password with your MySQL password.\n" +
                "- Or set the BLOOD_DB_URL, BLOOD_DB_USER, and BLOOD_DB_PASSWORD environment variables.",
                "Database Connection Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // 4. Launch UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
