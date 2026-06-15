package util;

import java.io.File;
import java.io.IOException;
import java.util.logging.*;

/**
 * AppLogger – Centralized logging for the application.
 *
 * Configures a single named Logger with:
 *   • ConsoleHandler  (INFO and above)
 *   • FileHandler     (ALL levels → logs/app.log)
 *
 * Usage:
 *   AppLogger.get().info("User logged in: " + username);
 *   AppLogger.get().severe("Database error: " + e.getMessage());
 *
 * Java features: java.util.logging, Formatter, singleton pattern.
 */
public final class AppLogger {

    private static final String LOGGER_NAME = "BloodDonorSystem";
    private static final Logger LOGGER = Logger.getLogger(LOGGER_NAME);
    private static boolean initialized = false;

    // Private constructor – utility class
    private AppLogger() {}

    /**
     * Returns the application-wide logger, initializing it on first call.
     */
    public static Logger get() {
        if (!initialized) {
            synchronized (AppLogger.class) {
                if (!initialized) {
                    configure();
                    initialized = true;
                }
            }
        }
        return LOGGER;
    }

    // ---------------------------------------------------------------
    //  Configuration
    // ---------------------------------------------------------------

    private static void configure() {
        LOGGER.setUseParentHandlers(false);
        LOGGER.setLevel(Level.ALL);

        // 1. Console handler – INFO and above
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.INFO);
        consoleHandler.setFormatter(new AppFormatter());
        LOGGER.addHandler(consoleHandler);

        // 2. File handler – ALL levels
        try {
            File logDir = new File("logs");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
            FileHandler fileHandler = new FileHandler("logs/app.log", 5_000_000, 3, true);
            fileHandler.setLevel(Level.ALL);
            fileHandler.setFormatter(new AppFormatter());
            LOGGER.addHandler(fileHandler);
        } catch (IOException e) {
            System.err.println("[Logger] Could not create log file: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    //  Custom Formatter
    // ---------------------------------------------------------------

    /**
     * Clean, single-line log format:
     *   2024-06-14 07:30:15 [INFO]  ClassName.method – Message
     */
    private static class AppFormatter extends Formatter {
        @Override
        public String format(LogRecord record) {
            String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new java.util.Date(record.getMillis()));

            String source = record.getSourceClassName() != null
                    ? record.getSourceClassName().substring(
                          record.getSourceClassName().lastIndexOf('.') + 1)
                    : "Unknown";
            String method = record.getSourceMethodName() != null
                    ? record.getSourceMethodName()
                    : "";

            return String.format("%s [%-7s] %s.%s – %s%n",
                    timestamp,
                    record.getLevel().getName(),
                    source,
                    method,
                    formatMessage(record));
        }
    }
}
