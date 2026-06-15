package dao;

import database.DatabaseConnection;
import model.Donor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DonorDAO – Data Access Object for the `donors` table.
 *
 * Provides full CRUD plus search by blood group.
 * All queries use PreparedStatement.
 */
public class DonorDAO {

    // ---------------------------------------------------------------
    //  Create
    // ---------------------------------------------------------------

    /**
     * Inserts a new donor record.
     *
     * @param donor  fully populated Donor object (id is ignored / auto-generated)
     * @return       generated primary key
     */
    public int add(Donor donor) throws DAOException {
        String sql = "INSERT INTO donors "
                   + "(full_name, blood_group, age, phone, email, address, "
                   + " last_donation_date, is_available, user_id) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindDonor(ps, donor);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DAOException("Add donor failed: " + e.getMessage(), e);
        }
        return -1;
    }

    // ---------------------------------------------------------------
    //  Read
    // ---------------------------------------------------------------

    /** Returns every donor, most recently added first. */
    public List<Donor> getAll() throws DAOException {
        List<Donor> list = new ArrayList<>();
        String sql = "SELECT * FROM donors ORDER BY created_at DESC";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DAOException("Fetch all donors failed: " + e.getMessage(), e);
        }
        return list;
    }

    /** Finds a donor by primary key. */
    public Donor findById(int id) throws DAOException {
        String sql = "SELECT * FROM donors WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Find donor failed: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Searches available donors by blood group.
     * Pass an empty / null string to return ALL available donors.
     *
     * @param bloodGroup  e.g. "A+", "O-", or null/empty for all
     * @return            list of matching available donors
     */
    public List<Donor> searchByBloodGroup(String bloodGroup) throws DAOException {
        List<Donor> list = new ArrayList<>();
        String sql;
        PreparedStatement ps;
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (bloodGroup == null || bloodGroup.isBlank()) {
                sql = "SELECT * FROM donors WHERE is_available = 1 ORDER BY full_name";
                ps  = conn.prepareStatement(sql);
            } else {
                sql = "SELECT * FROM donors WHERE blood_group = ? AND is_available = 1 ORDER BY full_name";
                ps  = conn.prepareStatement(sql);
                ps.setString(1, bloodGroup);
            }
            try (ps; ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Search donors failed: " + e.getMessage(), e);
        }
        return list;
    }

    /** Full-text search across name, phone, address. */
    public List<Donor> search(String keyword) throws DAOException {
        List<Donor> list = new ArrayList<>();
        String sql = "SELECT * FROM donors WHERE "
                   + "full_name LIKE ? OR phone LIKE ? OR address LIKE ? "
                   + "ORDER BY full_name";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Donor search failed: " + e.getMessage(), e);
        }
        return list;
    }

    /** Returns count of available donors. */
    public int countAvailable() throws DAOException {
        String sql = "SELECT COUNT(*) FROM donors WHERE is_available = 1";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DAOException("Count donors failed: " + e.getMessage(), e);
        }
        return 0;
    }

    /** Returns total donors count. */
    public int countAll() throws DAOException {
        String sql = "SELECT COUNT(*) FROM donors";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DAOException("Count all donors failed: " + e.getMessage(), e);
        }
        return 0;
    }

    // ---------------------------------------------------------------
    //  Update
    // ---------------------------------------------------------------

    /** Updates all editable fields of an existing donor. */
    public boolean update(Donor donor) throws DAOException {
        String sql = "UPDATE donors SET "
                   + "full_name=?, blood_group=?, age=?, phone=?, email=?, "
                   + "address=?, last_donation_date=?, is_available=?, user_id=? "
                   + "WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            bindDonor(ps, donor);
            ps.setInt(10, donor.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Update donor failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Delete
    // ---------------------------------------------------------------

    /** Permanently removes a donor record. */
    public boolean delete(int id) throws DAOException {
        String sql = "DELETE FROM donors WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Delete donor failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Private helpers
    // ---------------------------------------------------------------

    /**
     * Binds all Donor fields to a PreparedStatement (positions 1-9).
     * Shared between add() and update().
     */
    private void bindDonor(PreparedStatement ps, Donor d) throws SQLException {
        ps.setString(1, d.getFullName());
        ps.setString(2, d.getBloodGroup());
        ps.setInt(3, d.getAge());
        ps.setString(4, d.getPhone());
        ps.setString(5, d.getEmail());
        ps.setString(6, d.getAddress());
        if (d.getLastDonationDate() != null) {
            ps.setDate(7, Date.valueOf(d.getLastDonationDate()));
        } else {
            ps.setNull(7, Types.DATE);
        }
        ps.setBoolean(8, d.isAvailable());
        if (d.getUserId() != null) {
            ps.setInt(9, d.getUserId());
        } else {
            ps.setNull(9, Types.INTEGER);
        }
    }

    /** Maps a ResultSet row to a Donor object. */
    private Donor mapRow(ResultSet rs) throws SQLException {
        Donor d = new Donor();
        d.setId(rs.getInt("id"));
        d.setFullName(rs.getString("full_name"));
        d.setBloodGroup(rs.getString("blood_group"));
        d.setAge(rs.getInt("age"));
        d.setPhone(rs.getString("phone"));
        d.setEmail(rs.getString("email"));
        d.setAddress(rs.getString("address"));
        Date date = rs.getDate("last_donation_date");
        if (date != null) d.setLastDonationDate(date.toLocalDate());
        d.setAvailable(rs.getBoolean("is_available"));
        int userId = rs.getInt("user_id");
        if (!rs.wasNull()) d.setUserId(userId);
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) d.setCreatedAt(ts.toLocalDateTime());
        ts = rs.getTimestamp("updated_at");
        if (ts != null) d.setUpdatedAt(ts.toLocalDateTime());
        return d;
    }
}
