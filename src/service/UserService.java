package service;

import dao.DAOException;
import dao.UserDAO;
import model.User;
import util.AppLogger;
import util.PasswordUtil;

import java.util.List;
import java.util.logging.Logger;

/**
 * UserService – Business logic layer for user operations.
 *
 * Responsibilities:
 *   • Input validation before delegating to UserDAO
 *   • Password hashing and verification
 *   • Role enforcement
 *   • Encapsulating domain rules (e.g. "admin cannot delete self")
 *   • Activity logging
 *
 * Throws {@link ServiceException} for validation failures
 * and wraps {@link DAOException} for data-layer errors.
 */
public class UserService {

    private static final Logger LOG = AppLogger.get();

    private final UserDAO            userDAO    = new UserDAO();
    private final ActivityLogService logService = new ActivityLogService();

    // ---------------------------------------------------------------
    //  Authentication
    // ---------------------------------------------------------------

    /**
     * Authenticates a user login attempt.
     * Supports both hashed and legacy plain-text passwords (auto-migration).
     *
     * @param username  trimmed username
     * @param password  plain-text password
     * @return          the authenticated User, or null if credentials are wrong
     * @throws ServiceException if inputs are blank
     */
    public User login(String username, String password) throws ServiceException {
        if (username == null || username.isBlank())
            throw new ServiceException("Username cannot be empty.");
        if (password == null || password.isBlank())
            throw new ServiceException("Password cannot be empty.");
        try {
            User user = userDAO.findByUsername(username.trim());
            if (user == null || !user.isActive()) {
                LOG.info("Login failed: user not found or inactive – " + username);
                return null;
            }

            // Verify password (supports both hashed and plain-text)
            if (!PasswordUtil.verify(password, user.getPassword())) {
                LOG.info("Login failed: wrong password – " + username);
                return null;
            }

            // Auto-migrate plain-text passwords to hashed
            if (!PasswordUtil.isHashed(user.getPassword())) {
                String hashed = PasswordUtil.hash(password);
                userDAO.updatePassword(user.getId(), hashed);
                LOG.info("Auto-migrated password to SHA-256 hash for user: " + username);
            }

            LOG.info("User logged in successfully: " + username);
            logService.logUserAction(user.getId(), "LOGIN", "User logged in: " + username);
            return user;
        } catch (DAOException e) {
            throw new ServiceException("Login error: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Registration
    // ---------------------------------------------------------------

    /**
     * Validates and registers a new user with the "user" role.
     * Password is hashed with SHA-256 before storage.
     *
     * @param username  desired username
     * @param password  plain-text password
     * @param fullName  display name
     * @param email     contact email
     * @param phone     phone number
     * @return          generated user id
     * @throws ServiceException on validation failure or duplicate username/email
     */
    public int register(String username, String password, String fullName,
                        String email, String phone) throws ServiceException {
        // --- Field validation ---
        if (username == null || username.isBlank())
            throw new ServiceException("Username is required.");
        if (username.trim().length() < 4)
            throw new ServiceException("Username must be at least 4 characters.");
        if (password == null || password.length() < 6)
            throw new ServiceException("Password must be at least 6 characters.");
        if (fullName == null || fullName.isBlank())
            throw new ServiceException("Full name is required.");
        if (email == null || !email.matches("^[\\w.%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$"))
            throw new ServiceException("Enter a valid email address.");
        if (phone != null && !phone.isBlank() && !phone.matches("^[0-9+\\-() ]{7,20}$"))
            throw new ServiceException("Enter a valid phone number.");

        try {
            // --- Uniqueness checks ---
            if (userDAO.usernameExists(username.trim()))
                throw new ServiceException("Username '" + username + "' is already taken.");
            if (userDAO.emailExists(email.trim()))
                throw new ServiceException("Email '" + email + "' is already registered.");

            // Hash the password before storing
            String hashedPassword = PasswordUtil.hash(password);

            User user = new User(username.trim(), hashedPassword, fullName.trim(),
                                 email.trim(), phone, "user");
            int id = userDAO.register(user);

            LOG.info("New user registered: " + username + " (id=" + id + ")");
            logService.logUserAction(id, "REGISTER", "New user registered: " + username);
            return id;
        } catch (DAOException e) {
            throw new ServiceException("Registration failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  CRUD (admin)
    // ---------------------------------------------------------------

    /** Returns all system users (admin only). */
    public List<User> getAllUsers() throws ServiceException {
        try {
            return userDAO.getAllUsers();
        } catch (DAOException e) {
            throw new ServiceException("Failed to load users: " + e.getMessage(), e);
        }
    }

    /** Finds a user by id. */
    public User findById(int id) throws ServiceException {
        try {
            return userDAO.findById(id);
        } catch (DAOException e) {
            throw new ServiceException("Failed to find user: " + e.getMessage(), e);
        }
    }

    /**
     * Updates a user's editable profile fields.
     *
     * @param user  User object with updated values (id must be set)
     */
    public void updateUser(User user) throws ServiceException {
        if (user.getFullName() == null || user.getFullName().isBlank())
            throw new ServiceException("Full name cannot be empty.");
        if (user.getEmail() == null || !user.getEmail().matches("^[\\w.%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$"))
            throw new ServiceException("Enter a valid email address.");
        try {
            boolean updated = userDAO.update(user);
            if (!updated) throw new ServiceException("User not found or no change made.");
            LOG.info("User updated: id=" + user.getId());
        } catch (DAOException e) {
            throw new ServiceException("Update failed: " + e.getMessage(), e);
        }
    }

    /**
     * Deactivates (soft-deletes) a user.
     * Prevents an admin from deactivating their own account.
     *
     * @param targetId  user to deactivate
     * @param adminId   requesting admin's id
     */
    public void deactivateUser(int targetId, int adminId) throws ServiceException {
        if (targetId == adminId)
            throw new ServiceException("You cannot deactivate your own account.");
        try {
            boolean done = userDAO.deactivate(targetId);
            if (!done) throw new ServiceException("User not found.");
            LOG.info("User deactivated: id=" + targetId + " by admin=" + adminId);
            logService.logUserManagement(adminId, "USER_DEACTIVATED",
                "User deactivated: id=" + targetId, targetId);
        } catch (DAOException e) {
            throw new ServiceException("Deactivate failed: " + e.getMessage(), e);
        }
    }

    /**
     * Permanently deletes a user.
     * Prevents an admin from deleting their own account.
     */
    public void deleteUser(int targetId, int adminId) throws ServiceException {
        if (targetId == adminId)
            throw new ServiceException("You cannot delete your own account.");
        try {
            boolean done = userDAO.delete(targetId);
            if (!done) throw new ServiceException("User not found.");
            LOG.info("User deleted: id=" + targetId + " by admin=" + adminId);
            logService.logUserManagement(adminId, "USER_DELETED",
                "User permanently deleted: id=" + targetId, targetId);
        } catch (DAOException e) {
            throw new ServiceException("Delete failed: " + e.getMessage(), e);
        }
    }

    /** Updates password after verifying the old password. */
    public void changePassword(int userId, String oldPass, String newPass) throws ServiceException {
        if (newPass == null || newPass.length() < 6)
            throw new ServiceException("New password must be at least 6 characters.");
        try {
            User user = userDAO.findById(userId);
            if (user == null) throw new ServiceException("User not found.");

            // Verify old password (supports both hashed and plain-text)
            if (!PasswordUtil.verify(oldPass, user.getPassword()))
                throw new ServiceException("Current password is incorrect.");

            // Hash and store the new password
            String hashedNew = PasswordUtil.hash(newPass);
            userDAO.updatePassword(userId, hashedNew);
            LOG.info("Password changed for user: id=" + userId);
            logService.logUserAction(userId, "PASSWORD_CHANGED", "User changed password");
        } catch (DAOException e) {
            throw new ServiceException("Password change failed: " + e.getMessage(), e);
        }
    }
}
