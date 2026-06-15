package model;

import java.time.LocalDateTime;

/**
 * Notification – Model for the in-app notification system.
 *
 * Notifications alert users about events such as:
 *   • Blood requests matching their blood group
 *   • Status updates on their requests
 *   • System announcements
 */
public class Notification {

    public enum NotificationType {
        INFO("INFO"), WARNING("WARNING"), URGENT("URGENT"), SUCCESS("SUCCESS");

        private final String label;
        NotificationType(String label) { this.label = label; }
        public String getLabel() { return label; }

        public static NotificationType fromString(String label) {
            for (NotificationType t : values()) {
                if (t.label.equalsIgnoreCase(label)) return t;
            }
            return INFO;
        }

        @Override public String toString() { return label; }
    }

    private int              id;
    private int              userId;
    private String           title;
    private String           message;
    private NotificationType type;
    private boolean          read;
    private LocalDateTime    createdAt;

    // ---------------------------------------------------------------
    //  Constructors
    // ---------------------------------------------------------------

    public Notification() {}

    public Notification(int userId, String title, String message, NotificationType type) {
        this.userId  = userId;
        this.title   = title;
        this.message = message;
        this.type    = type;
        this.read    = false;
    }

    // ---------------------------------------------------------------
    //  Getters & Setters
    // ---------------------------------------------------------------

    public int getId()                         { return id; }
    public void setId(int id)                  { this.id = id; }

    public int getUserId()                     { return userId; }
    public void setUserId(int v)               { this.userId = v; }

    public String getTitle()                   { return title; }
    public void setTitle(String v)             { this.title = v; }

    public String getMessage()                 { return message; }
    public void setMessage(String v)           { this.message = v; }

    public NotificationType getType()          { return type; }
    public void setType(NotificationType v)    { this.type = v; }

    public boolean isRead()                    { return read; }
    public void setRead(boolean v)             { this.read = v; }

    public LocalDateTime getCreatedAt()        { return createdAt; }
    public void setCreatedAt(LocalDateTime v)  { this.createdAt = v; }

    @Override
    public String toString() {
        return "Notification{id=" + id + ", title='" + title + "', type=" + type + "}";
    }
}
