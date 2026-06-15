package dao;

import database.DatabaseConnection;
import model.BloodGroup;
import model.DonationEvent;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DonationHistoryDAO – Data Access Object for the `donation_history` table.
 *
 * Tracks individual blood donation events for donors.
 */
public class DonationHistoryDAO {

    /** Creates a new donation history record. */
    public int create(int donorId, java.time.LocalDate donationDate,
                      String location, String notes) throws DAOException {
        String sql = "INSERT INTO donation_history (donor_id, donation_date, location, notes) "
                   + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, donorId);
            ps.setDate(2, Date.valueOf(donationDate));
            ps.setString(3, location);
            ps.setString(4, notes);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DAOException("Create donation record failed: " + e.getMessage(), e);
        }
        return -1;
    }

    /** Returns all donation events for a specific donor. */
    public List<DonationEvent> getByDonor(int donorId) throws DAOException {
        List<DonationEvent> list = new ArrayList<>();
        String sql = "SELECT dh.*, d.full_name, d.blood_group FROM donation_history dh "
                   + "JOIN donors d ON dh.donor_id = d.id "
                   + "WHERE dh.donor_id = ? ORDER BY dh.donation_date DESC";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, donorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Fetch donor history failed: " + e.getMessage(), e);
        }
        return list;
    }

    /** Returns the most recent donation events across all donors. */
    public List<DonationEvent> getRecent(int limit) throws DAOException {
        List<DonationEvent> list = new ArrayList<>();
        String sql = "SELECT dh.*, d.full_name, d.blood_group FROM donation_history dh "
                   + "JOIN donors d ON dh.donor_id = d.id "
                   + "ORDER BY dh.donation_date DESC LIMIT ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Fetch recent donations failed: " + e.getMessage(), e);
        }
        return list;
    }

    /** Deletes a donation record. */
    public boolean delete(int id) throws DAOException {
        String sql = "DELETE FROM donation_history WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Delete donation record failed: " + e.getMessage(), e);
        }
    }

    /** Returns count of donations by a donor. */
    public int countByDonor(int donorId) throws DAOException {
        String sql = "SELECT COUNT(*) FROM donation_history WHERE donor_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, donorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DAOException("Count donations failed: " + e.getMessage(), e);
        }
        return 0;
    }

    // ---------------------------------------------------------------
    //  Row mapper
    // ---------------------------------------------------------------

    private DonationEvent mapRow(ResultSet rs) throws SQLException {
        BloodGroup bg;
        try {
            bg = BloodGroup.fromString(rs.getString("blood_group"));
        } catch (IllegalArgumentException e) {
            bg = BloodGroup.O_POS; // fallback
        }
        Timestamp ts = rs.getTimestamp("created_at");
        return new DonationEvent(
            rs.getInt("id"),
            rs.getInt("donor_id"),
            rs.getString("full_name"),
            bg,
            rs.getDate("donation_date").toLocalDate(),
            rs.getString("location"),
            rs.getString("notes"),
            ts != null ? ts.toLocalDateTime() : null
        );
    }
}
