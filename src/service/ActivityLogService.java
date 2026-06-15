package service;

import dao.ActivityLogDAO;
import dao.DAOException;
import model.ActivityLog;
import util.AppLogger;

import java.util.List;

/**
 * ActivityLogService – Business logic for the admin audit trail.
 *
 * Provides a simple API for logging system events.
 * All log operations are fire-and-forget (errors are logged but
 * never bubble up to interrupt the main operation).
 */
public class ActivityLogService {

    private final ActivityLogDAO logDAO = new ActivityLogDAO();

    // ---------------------------------------------------------------
    //  Log events (fire-and-forget)
    // ---------------------------------------------------------------

    /**
     * Records a system activity event.
     * Errors are logged silently and never thrown.
     *
     * @param userId      the user who performed the action (nullable for system events)
     * @param action      short action description (e.g. "DONOR_ADDED")
     * @param details     human-readable details
     * @param entityType  the type of entity affected (e.g. "donor", "request")
     * @param entityId    the ID of the affected entity (nullable)
     */
    public void log(Integer userId, String action, String details,
                    String entityType, Integer entityId) {
        try {
            ActivityLog entry = new ActivityLog(userId, action, details, entityType, entityId);
            logDAO.create(entry);
        } catch (DAOException e) {
            // Activity logging should never break the main flow
            AppLogger.get().warning("Failed to log activity: " + e.getMessage());
        }
    }

    /** Convenience: log a user-initiated action. */
    public void logUserAction(int userId, String action, String details) {
        log(userId, action, details, null, null);
    }

    /** Convenience: log a donor-related action. */
    public void logDonorAction(int userId, String action, String details, int donorId) {
        log(userId, action, details, "donor", donorId);
    }

    /** Convenience: log a request-related action. */
    public void logRequestAction(int userId, String action, String details, int requestId) {
        log(userId, action, details, "request", requestId);
    }

    /** Convenience: log a user-management action. */
    public void logUserManagement(int adminId, String action, String details, int targetUserId) {
        log(adminId, action, details, "user", targetUserId);
    }

    // ---------------------------------------------------------------
    //  Read
    // ---------------------------------------------------------------

    /** Returns the most recent activity log entries. */
    public List<ActivityLog> getRecentActivity(int limit) throws ServiceException {
        try {
            return logDAO.getRecent(limit);
        } catch (DAOException e) {
            throw new ServiceException("Failed to load activity log: " + e.getMessage(), e);
        }
    }

    /** Returns all activity log entries (up to 100). */
    public List<ActivityLog> getAllActivity() throws ServiceException {
        try {
            return logDAO.findAll();
        } catch (DAOException e) {
            throw new ServiceException("Failed to load activity log: " + e.getMessage(), e);
        }
    }
}
