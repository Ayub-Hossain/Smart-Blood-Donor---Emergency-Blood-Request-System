package service;

import dao.DAOException;
import dao.NotificationDAO;
import model.Notification;
import model.Notification.NotificationType;
import util.AppLogger;

import java.util.List;

/**
 * NotificationService – Business logic for the notification system.
 *
 * Provides methods to send notifications to users and manage
 * their read/unread state.
 */
public class NotificationService {

    private final NotificationDAO notificationDAO = new NotificationDAO();

    // ---------------------------------------------------------------
    //  Send notifications
    // ---------------------------------------------------------------

    /**
     * Sends a notification to a specific user.
     *
     * @param userId   target user
     * @param title    notification title
     * @param message  notification body
     * @param type     notification type (INFO, WARNING, URGENT, SUCCESS)
     */
    public void send(int userId, String title, String message,
                     NotificationType type) throws ServiceException {
        Notification n = new Notification(userId, title, message, type);
        try {
            notificationDAO.create(n);
            AppLogger.get().info("Notification sent to user " + userId + ": " + title);
        } catch (DAOException e) {
            throw new ServiceException("Failed to send notification: " + e.getMessage(), e);
        }
    }

    /** Convenience method for INFO-type notifications. */
    public void sendInfo(int userId, String title, String message) throws ServiceException {
        send(userId, title, message, NotificationType.INFO);
    }

    /** Convenience method for URGENT-type notifications. */
    public void sendUrgent(int userId, String title, String message) throws ServiceException {
        send(userId, title, message, NotificationType.URGENT);
    }

    /** Convenience method for SUCCESS-type notifications. */
    public void sendSuccess(int userId, String title, String message) throws ServiceException {
        send(userId, title, message, NotificationType.SUCCESS);
    }

    // ---------------------------------------------------------------
    //  Read
    // ---------------------------------------------------------------

    /** Returns all notifications for a user. */
    public List<Notification> getUserNotifications(int userId) throws ServiceException {
        try {
            return notificationDAO.getByUser(userId);
        } catch (DAOException e) {
            throw new ServiceException("Failed to load notifications: " + e.getMessage(), e);
        }
    }

    /** Returns count of unread notifications for a user. */
    public int countUnread(int userId) throws ServiceException {
        try {
            return notificationDAO.countUnread(userId);
        } catch (DAOException e) {
            throw new ServiceException("Failed to count unread: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Update
    // ---------------------------------------------------------------

    /** Marks a notification as read. */
    public void markAsRead(int notificationId) throws ServiceException {
        try {
            Notification n = notificationDAO.findById(notificationId);
            if (n != null) {
                n.setRead(true);
                notificationDAO.update(n);
            }
        } catch (DAOException e) {
            throw new ServiceException("Failed to mark as read: " + e.getMessage(), e);
        }
    }

    /** Marks all notifications as read for a user. */
    public void markAllRead(int userId) throws ServiceException {
        try {
            notificationDAO.markAllRead(userId);
        } catch (DAOException e) {
            throw new ServiceException("Failed to mark all read: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Delete
    // ---------------------------------------------------------------

    /** Deletes a notification. */
    public void deleteNotification(int id) throws ServiceException {
        try {
            notificationDAO.delete(id);
        } catch (DAOException e) {
            throw new ServiceException("Failed to delete notification: " + e.getMessage(), e);
        }
    }
}
