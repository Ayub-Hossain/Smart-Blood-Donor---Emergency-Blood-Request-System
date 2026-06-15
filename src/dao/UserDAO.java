package dao;

import database.DatabaseConnection;
import model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UserDAO – Data Access Object for the `users` table.
 *
 * Implements GenericDAO interface for consistent CRUD operations.
 * All database interactions use PreparedStatement to prevent SQL injection.
 * Every method declares a checked DAOException on failure.
 */
public class UserDAO implements GenericDAO<User, Integer> {

    // ---------------------------------------------------------------
    //  GenericDAO implementation
    // ---------------------------------------------------------------

    @Override
    public User findById(Integer id) throws DAOException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Find user failed: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<User> findAll() throws DAOException {
        return getAllUsers();
    }

    @Override
    public Integer create(User user) throws DAOException {
        return register(user);
    }

    @Override
    public boolean update(User user) throws DAOException {
        String sql = "UPDATE users SET full_name=?, email=?, phone=?, role=?, is_active=? "
                   + "WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getRole());
            ps.setBoolean(5, user.isActive());
            ps.setInt(6, user.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Update user failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Integer userId) throws DAOException {
        String sql = "DELETE FROM users WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Delete user failed: " + e.getMessage(), e);
        }
    }

    @Override
    public int count() throws DAOException {
        String sql = "SELECT COUNT(*) FROM users";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DAOException("Count users failed: " + e.getMessage(), e);
        }
        return 0;
    }

    // ---------------------------------------------------------------
    //  Authentication
    // ---------------------------------------------------------------

    /**
     * Finds a user by username (for password verification in Java layer).
     *
     * @param username  plain username
     * @return          matching User object, or null if not found
     */
    public User findByUsername(String username) throws DAOException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Find user by username failed: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Validates login credentials (legacy method – kept for backward compatibility).
     * For new code, use findByUsername + PasswordUtil.verify() instead.
     *
     * @param username  plain username
     * @param password  plain password (in production, compare hashes)
     * @return          matching User object, or null if not found
     */
    public User login(String username, String password) throws DAOException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND is_active = 1";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Login failed: " + e.getMessage(), e);
        }
        return null;
    }

    // ---------------------------------------------------------------
    //  Create
    // ---------------------------------------------------------------

    /**
     * Registers a new user.
     *
     * @param user  User object with all required fields populated
     * @return      generated primary key id
     */
    public int register(User user) throws DAOException {
        String sql = "INSERT INTO users (username, password, full_name, email, phone, role) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getRole() == null ? "user" : user.getRole());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DAOException("Registration failed: " + e.getMessage(), e);
        }
        return -1;
    }

    // ---------------------------------------------------------------
    //  Read
    // ---------------------------------------------------------------

    /** Returns all users in the system (admin use). */
    public List<User> getAllUsers() throws DAOException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Failed to fetch users: " + e.getMessage(), e);
        }
        return users;
    }

    /** Checks whether a username is already taken. */
    public boolean usernameExists(String username) throws DAOException {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DAOException("Username check failed: " + e.getMessage(), e);
        }
    }

    /** Checks whether an email is already taken. */
    public boolean emailExists(String email) throws DAOException {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DAOException("Email check failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Update
    // ---------------------------------------------------------------

    /** Updates a user's password. */
    public boolean updatePassword(int userId, String newPassword) throws DAOException {
        String sql = "UPDATE users SET password=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Password update failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Delete
    // ---------------------------------------------------------------

    /** Soft-deletes a user by setting is_active = 0. */
    public boolean deactivate(int userId) throws DAOException {
        String sql = "UPDATE users SET is_active=0 WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DAOException("Deactivate user failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Private helpers
    // ---------------------------------------------------------------

    /** Maps a ResultSet row to a User object. */
    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setRole(rs.getString("role"));
        u.setActive(rs.getBoolean("is_active"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) u.setCreatedAt(ts.toLocalDateTime());
        ts = rs.getTimestamp("updated_at");
        if (ts != null) u.setUpdatedAt(ts.toLocalDateTime());
        return u;
    }
}
