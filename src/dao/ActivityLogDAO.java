package dao;

import database.DatabaseConnection;
import model.ActivityLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ActivityLogDAO – Data Access Object for the `activity_log` table.
 *
 * Records system events for admin audit trails.
 * Implements GenericDAO interface for consistency.
 */
public class ActivityLogDAO implements GenericDAO<ActivityLog, Integer> {

    @Override
    public ActivityLog findById(Integer id) throws DAOException {
        String sql = "SELECT a.*, u.full_name AS user_name FROM activity_log a "
                   + "LEFT JOIN users u ON a.user_id = u.id WHERE a.id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Find activity failed: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<ActivityLog> findAll() throws DAOException {
        return getRecent(100);
    }

    @Override
    public Integer create(ActivityLog log) throws DAOException {
        String sql = "INSERT INTO activity_log (user_id, action, details, entity_type, entity_id) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (log.getUserId() != null) {
                ps.setInt(1, log.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, log.getAction());
            ps.setString(3, log.getDetails());
            ps.setString(4, log.getEntityType());
            if (log.getEntityId() != null) {
                ps.setInt(5, log.getEntityId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DAOException("Create activity log failed: " + e.getMessage(), e);
        }
        return -1;
    }

    @Override
    public boolean update(ActivityLog log) throws DAOException {
        // Activity logs are immutable – no update needed
        return false;
    }

    @Override
    public boolean delete(Integer id) throws DAOException {
        String sql = "DELETE FROM activity_log WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Delete activity log failed: " + e.getMessage(), e);
        }
    }

    @Override
    public int count() throws DAOException {
        String sql = "SELECT COUNT(*) FROM activity_log";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DAOException("Count activity log failed: " + e.getMessage(), e);
        }
        return 0;
    }

    // ---------------------------------------------------------------
    //  Custom queries
    // ---------------------------------------------------------------

    /** Returns the most recent N activity log entries with user names. */
    public List<ActivityLog> getRecent(int limit) throws DAOException {
        List<ActivityLog> list = new ArrayList<>();
        String sql = "SELECT a.*, u.full_name AS user_name FROM activity_log a "
                   + "LEFT JOIN users u ON a.user_id = u.id "
                   + "ORDER BY a.created_at DESC LIMIT ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Fetch recent activity failed: " + e.getMessage(), e);
        }
        return list;
    }

    // ---------------------------------------------------------------
    //  Row mapper
    // ---------------------------------------------------------------

    private ActivityLog mapRow(ResultSet rs) throws SQLException {
        ActivityLog log = new ActivityLog();
        log.setId(rs.getInt("id"));
        int userId = rs.getInt("user_id");
        if (!rs.wasNull()) log.setUserId(userId);
        try {
            log.setUserName(rs.getString("user_name"));
        } catch (SQLException ignored) {
            // user_name column may not be present in all queries
        }
        log.setAction(rs.getString("action"));
        log.setDetails(rs.getString("details"));
        log.setEntityType(rs.getString("entity_type"));
        int entityId = rs.getInt("entity_id");
        if (!rs.wasNull()) log.setEntityId(entityId);
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) log.setCreatedAt(ts.toLocalDateTime());
        return log;
    }
}
