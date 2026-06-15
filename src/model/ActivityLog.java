package model;

import java.time.LocalDateTime;

/**
 * ActivityLog – Model for the admin audit trail.
 *
 * Records who did what and when, enabling full traceability
 * of system operations.
 */
public class ActivityLog {

    private int           id;
    private Integer       userId;
    private String        userName;       // joined field for display
    private String        action;
    private String        details;
    private String        entityType;     // "donor", "request", "user"
    private Integer       entityId;
    private LocalDateTime createdAt;

    // ---------------------------------------------------------------
    //  Constructors
    // ---------------------------------------------------------------

    public ActivityLog() {}

    public ActivityLog(Integer userId, String action, String details,
                       String entityType, Integer entityId) {
        this.userId     = userId;
        this.action     = action;
        this.details    = details;
        this.entityType = entityType;
        this.entityId   = entityId;
    }

    // ---------------------------------------------------------------
    //  Getters & Setters
    // ---------------------------------------------------------------

    public int getId()                         { return id; }
    public void setId(int id)                  { this.id = id; }

    public Integer getUserId()                 { return userId; }
    public void setUserId(Integer v)           { this.userId = v; }

    public String getUserName()                { return userName; }
    public void setUserName(String v)          { this.userName = v; }

    public String getAction()                  { return action; }
    public void setAction(String v)            { this.action = v; }

    public String getDetails()                 { return details; }
    public void setDetails(String v)           { this.details = v; }

    public String getEntityType()              { return entityType; }
    public void setEntityType(String v)        { this.entityType = v; }

    public Integer getEntityId()               { return entityId; }
    public void setEntityId(Integer v)         { this.entityId = v; }

    public LocalDateTime getCreatedAt()        { return createdAt; }
    public void setCreatedAt(LocalDateTime v)  { this.createdAt = v; }

    @Override
    public String toString() {
        return "ActivityLog{action='" + action + "', entity=" + entityType + "#" + entityId + "}";
    }
}
