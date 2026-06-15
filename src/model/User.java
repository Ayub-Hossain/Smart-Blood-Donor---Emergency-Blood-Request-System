package model;

import java.time.LocalDateTime;

/**
 * User – domain model representing a system user.
 *
 * Fields map directly to the `users` table columns.
 * Follows JavaBean conventions: private fields + public getters/setters.
 */
public class User {

    private int           id;
    private String        username;
    private String        password;
    private String        fullName;
    private String        email;
    private String        phone;
    private String        role;          // "admin" | "user"
    private boolean       active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ---------------------------------------------------------------
    //  Constructors
    // ---------------------------------------------------------------

    /** Default no-arg constructor (required for DAO mapping). */
    public User() {}

    /** Convenience constructor for creating a new user (id auto-generated). */
    public User(String username, String password, String fullName,
                String email, String phone, String role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email    = email;
        this.phone    = phone;
        this.role     = role;
        this.active   = true;
    }

    // ---------------------------------------------------------------
    //  Getters & Setters
    // ---------------------------------------------------------------

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }

    public String getUsername()             { return username; }
    public void setUsername(String v)       { this.username = v; }

    public String getPassword()             { return password; }
    public void setPassword(String v)       { this.password = v; }

    public String getFullName()             { return fullName; }
    public void setFullName(String v)       { this.fullName = v; }

    public String getEmail()                { return email; }
    public void setEmail(String v)          { this.email = v; }

    public String getPhone()                { return phone; }
    public void setPhone(String v)          { this.phone = v; }

    public String getRole()                 { return role; }
    public void setRole(String v)           { this.role = v; }

    public boolean isActive()               { return active; }
    public void setActive(boolean v)        { this.active = v; }

    public LocalDateTime getCreatedAt()     { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }

    public LocalDateTime getUpdatedAt()     { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v) { this.updatedAt = v; }

    // ---------------------------------------------------------------
    //  Utility
    // ---------------------------------------------------------------

    /** Returns true when this user has the admin role. */
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username +
               "', role='" + role + "'}";
    }
}
