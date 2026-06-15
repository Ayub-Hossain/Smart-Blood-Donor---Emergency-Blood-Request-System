package database;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DatabaseConnection – Singleton JDBC connection manager.
 *
 * Responsibilities:
 *   • Load the MySQL JDBC driver once.
 *   • Provide a single shared Connection for the application lifecycle.
 *   • Allow explicit close on application exit.
 *
 * Configuration: create db.properties in the project root or set environment
 * variables with the same names.
 */
public class DatabaseConnection {

    private static final String DEFAULT_DB_URL = "jdbc:mysql://localhost:3306/blood_donor_system"
            + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DEFAULT_DB_USER = "root";
    private static final String DEFAULT_DB_PASSWORD = "";
    private static final String CONFIG_FILE = "db.properties";

    private static Connection connection = null;

    // Private constructor – prevents external instantiation
    private DatabaseConnection() {}

    /**
     * Returns the singleton Connection.
     * If the connection is closed or null, a new one is created.
     *
     * @return a live {@link Connection} to the blood_donor_system database
     * @throws RuntimeException if the driver cannot be loaded or the
     *                          connection cannot be established
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");

                Properties config = loadConfig();
                String dbUrl = getSetting(config, "BLOOD_DB_URL", DEFAULT_DB_URL);
                String dbUser = getSetting(config, "BLOOD_DB_USER", DEFAULT_DB_USER);
                String dbPassword = getSetting(config, "BLOOD_DB_PASSWORD", DEFAULT_DB_PASSWORD);

                try {
                    if ("your_mysql_password".equals(dbPassword)) {
                        throw new SQLException("db.properties still contains the placeholder MySQL password.");
                    }
                    connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
                } catch (SQLException firstError) {
                    connection = promptForCredentialsAndConnect(dbUrl, dbUser, firstError);
                }

                if (connection != null) {
                    System.out.println("[DB] Connected to MySQL database successfully.");
                }
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                    "MySQL JDBC Driver not found.\n" +
                            "Add mysql-connector-j-x.x.x.jar to your classpath.", e);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Cannot connect to MySQL.\n" +
                            "Check db.properties, confirm MySQL is running, and import schema.sql.\n" +
                            "Error: " + e.getMessage(), e);
        }
        return connection;
    }

    private static Properties loadConfig() {
        Properties props = new Properties();
        File configFile = new File(CONFIG_FILE);
        if (configFile.exists()) {
            try (FileInputStream stream = new FileInputStream(configFile)) {
                props.load(stream);
            } catch (IOException e) {
                System.err.println("[DB] Could not read " + CONFIG_FILE + ": " + e.getMessage());
            }
        }
        return props;
    }

    private static String getSetting(Properties config, String key, String defaultValue) {
        return System.getenv().getOrDefault(key, config.getProperty(key, defaultValue));
    }

    private static Connection promptForCredentialsAndConnect(String dbUrl, String defaultUser,
                                                              SQLException reason) throws SQLException {
        String message = "Unable to connect to MySQL with current settings:\n"
                + "URL: " + dbUrl + "\n"
                + "User: " + defaultUser + "\n"
                + "Error: " + reason.getMessage() + "\n\n"
                + "Enter your MySQL username and password to continue.\n"
                + "Leave the password empty only if your MySQL root account has no password.";

        JTextField userField = new JTextField(defaultUser);
        JPasswordField passwordField = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("MySQL URL:"));
        JTextField urlField = new JTextField(dbUrl);
        panel.add(urlField);
        panel.add(new JLabel("MySQL Username:"));
        panel.add(userField);
        panel.add(new JLabel("MySQL Password:"));
        panel.add(passwordField);

        int result = JOptionPane.showConfirmDialog(null, panel, "MySQL Connection Required",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.ERROR_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String url = urlField.getText().trim();
            String user = userField.getText().trim();
            String password = new String(passwordField.getPassword());
            try {
                return DriverManager.getConnection(url, user, password);
            } catch (SQLException e) {
                String passwordHint = password.isEmpty()
                        ? " You submitted an empty password; enter your real MySQL password or save it in db.properties."
                        : "";
                throw new SQLException("Connection failed after manual credentials entry: "
                        + e.getMessage() + passwordHint, e);
            }
        }

        throw reason;
    }

    /**
     * Closes the shared connection.
     * Call this once from the application shutdown hook.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[DB] Connection closed.");
            } catch (SQLException e) {
                System.err.println("[DB] Error closing connection: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }
}
