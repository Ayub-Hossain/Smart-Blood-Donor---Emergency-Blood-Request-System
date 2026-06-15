package dao;

import database.DatabaseConnection;
import model.BloodRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BloodRequestDAO – Data Access Object for the `blood_requests` table.
 *
 * Provides full CRUD plus status management for emergency blood requests.
 * Joins with `users` for display names where needed.
 */
public class BloodRequestDAO {

    // ---------------------------------------------------------------
    //  Create
    // ---------------------------------------------------------------

    /**
     * Inserts a new blood request.
     *
     * @param req  fully populated BloodRequest object
     * @return     generated primary key
     */
    public int create(BloodRequest req) throws DAOException {
        String sql = "INSERT INTO blood_requests "
                   + "(patient_name, blood_group, hospital_name, contact_phone, "
                   + " required_date, urgency_level, status, notes, requested_by) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindRequest(ps, req);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DAOException("Create blood request failed: " + e.getMessage(), e);
        }
        return -1;
    }

    // ---------------------------------------------------------------
    //  Read
    // ---------------------------------------------------------------

    /**
     * Returns all requests joined with requester's full_name,
     * ordered by urgency and creation date.
     */
    public List<BloodRequest> getAll() throws DAOException {
        List<BloodRequest> list = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name AS requester_name "
                   + "FROM blood_requests r "
                   + "JOIN users u ON r.requested_by = u.id "
                   + "ORDER BY FIELD(r.urgency_level,'Critical','High','Medium','Low'), "
                   + "r.created_at DESC";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DAOException("Fetch all requests failed: " + e.getMessage(), e);
        }
        return list;
    }

    /** Returns requests submitted by a specific user. */
    public List<BloodRequest> getByUser(int userId) throws DAOException {
        List<BloodRequest> list = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name AS requester_name "
                   + "FROM blood_requests r "
                   + "JOIN users u ON r.requested_by = u.id "
                   + "WHERE r.requested_by = ? "
                   + "ORDER BY r.created_at DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Fetch user requests failed: " + e.getMessage(), e);
        }
        return list;
    }

    /** Returns requests filtered by status. */
    public List<BloodRequest> getByStatus(String status) throws DAOException {
        List<BloodRequest> list = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name AS requester_name "
                   + "FROM blood_requests r "
                   + "JOIN users u ON r.requested_by = u.id "
                   + "WHERE r.status = ? ORDER BY r.created_at DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Fetch requests by status failed: " + e.getMessage(), e);
        }
        return list;
    }

    /** Finds a single request by primary key. */
    public BloodRequest findById(int id) throws DAOException {
        String sql = "SELECT r.*, u.full_name AS requester_name "
                   + "FROM blood_requests r "
                   + "JOIN users u ON r.requested_by = u.id "
                   + "WHERE r.id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Find request failed: " + e.getMessage(), e);
        }
        return null;
    }

    /** Returns count of pending requests. */
    public int countPending() throws DAOException {
        String sql = "SELECT COUNT(*) FROM blood_requests WHERE status = 'Pending'";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DAOException("Count pending failed: " + e.getMessage(), e);
        }
        return 0;
    }

    /** Returns total requests count. */
    public int countAll() throws DAOException {
        String sql = "SELECT COUNT(*) FROM blood_requests";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DAOException("Count all requests failed: " + e.getMessage(), e);
        }
        return 0;
    }

    // ---------------------------------------------------------------
    //  Update
    // ---------------------------------------------------------------

    /** Updates all fields of an existing blood request. */
    public boolean update(BloodRequest req) throws DAOException {
        String sql = "UPDATE blood_requests SET "
                   + "patient_name=?, blood_group=?, hospital_name=?, contact_phone=?, "
                   + "required_date=?, urgency_level=?, status=?, notes=?, requested_by=? "
                   + "WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            bindRequest(ps, req);
            ps.setInt(10, req.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Update request failed: " + e.getMessage(), e);
        }
    }

    /**
     * Updates only the status field (most common operation).
     *
     * @param id      request primary key
     * @param status  one of: Pending, Fulfilled, Cancelled
     */
    public boolean updateStatus(int id, String status) throws DAOException {
        String sql = "UPDATE blood_requests SET status=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Update status failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Delete
    // ---------------------------------------------------------------

    /** Permanently deletes a blood request. */
    public boolean delete(int id) throws DAOException {
        String sql = "DELETE FROM blood_requests WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Delete request failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Private helpers
    // ---------------------------------------------------------------

    /** Binds BloodRequest fields to PreparedStatement positions 1-9. */
    private void bindRequest(PreparedStatement ps, BloodRequest r) throws SQLException {
        ps.setString(1, r.getPatientName());
        ps.setString(2, r.getBloodGroup());
        ps.setString(3, r.getHospitalName());
        ps.setString(4, r.getContactPhone());
        ps.setDate(5, Date.valueOf(r.getRequiredDate()));
        ps.setString(6, r.getUrgencyLevel());
        ps.setString(7, r.getStatus());
        ps.setString(8, r.getNotes());
        ps.setInt(9, r.getRequestedBy());
    }

    /** Maps a ResultSet row (with joined requester_name) to a BloodRequest. */
    private BloodRequest mapRow(ResultSet rs) throws SQLException {
        BloodRequest r = new BloodRequest();
        r.setId(rs.getInt("id"));
        r.setPatientName(rs.getString("patient_name"));
        r.setBloodGroup(rs.getString("blood_group"));
        r.setHospitalName(rs.getString("hospital_name"));
        r.setContactPhone(rs.getString("contact_phone"));
        Date date = rs.getDate("required_date");
        if (date != null) r.setRequiredDate(date.toLocalDate());
        r.setUrgencyLevel(rs.getString("urgency_level"));
        r.setStatus(rs.getString("status"));
        r.setNotes(rs.getString("notes"));
        r.setRequestedBy(rs.getInt("requested_by"));
        r.setRequestedByName(rs.getString("requester_name"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) r.setCreatedAt(ts.toLocalDateTime());
        ts = rs.getTimestamp("updated_at");
        if (ts != null) r.setUpdatedAt(ts.toLocalDateTime());
        return r;
    }
}
