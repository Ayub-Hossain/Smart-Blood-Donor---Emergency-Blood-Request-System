package dao;

import database.DatabaseConnection;
import model.Notification;
import model.Notification.NotificationType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * NotificationDAO – Data Access Object for the `notifications` table.
 *
 * Implements GenericDAO with additional methods for user-specific
 * notification queries.
 */
public class NotificationDAO implements GenericDAO<Notification, Integer> {

    @Override
    public Notification findById(Integer id) throws DAOException {
        String sql = "SELECT * FROM notifications WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Find notification failed: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Notification> findAll() throws DAOException {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notifications ORDER BY created_at DESC";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DAOException("Fetch notifications failed: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Integer create(Notification n) throws DAOException {
        String sql = "INSERT INTO notifications (user_id, title, message, type) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, n.getUserId());
            ps.setString(2, n.getTitle());
            ps.setString(3, n.getMessage());
            ps.setString(4, n.getType().getLabel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DAOException("Create notification failed: " + e.getMessage(), e);
        }
        return -1;
    }

    @Override
    public boolean update(Notification n) throws DAOException {
        String sql = "UPDATE notifications SET is_read = ? WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setBoolean(1, n.isRead());
            ps.setInt(2, n.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Update notification failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Integer id) throws DAOException {
        String sql = "DELETE FROM notifications WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Delete notification failed: " + e.getMessage(), e);
        }
    }

    @Override
    public int count() throws DAOException {
        String sql = "SELECT COUNT(*) FROM notifications";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DAOException("Count notifications failed: " + e.getMessage(), e);
        }
        return 0;
    }

    // ---------------------------------------------------------------
    //  User-specific queries
    // ---------------------------------------------------------------

    /** Returns notifications for a specific user, newest first. */
    public List<Notification> getByUser(int userId) throws DAOException {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC LIMIT 50";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Fetch user notifications failed: " + e.getMessage(), e);
        }
        return list;
    }

    /** Returns count of unread notifications for a user. */
    public int countUnread(int userId) throws DAOException {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DAOException("Count unread failed: " + e.getMessage(), e);
        }
        return 0;
    }

    /** Marks all notifications as read for a user. */
    public void markAllRead(int userId) throws DAOException {
        String sql = "UPDATE notifications SET is_read = 1 WHERE user_id = ? AND is_read = 0";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Mark all read failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Row mapper
    // ---------------------------------------------------------------

    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getInt("id"));
        n.setUserId(rs.getInt("user_id"));
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));
        n.setType(NotificationType.fromString(rs.getString("type")));
        n.setRead(rs.getBoolean("is_read"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) n.setCreatedAt(ts.toLocalDateTime());
        return n;
    }
}
