package model;

/**
 * UserRole – Type-safe enum for system user roles.
 *
 * Encapsulates permission logic so the UI and service layers
 * can query role capabilities without hard-coding strings.
 *
 * Java features: enum with boolean permission methods.
 */
public enum UserRole {

    ADMIN("admin"),
    USER ("user");

    private final String label;

    UserRole(String label) {
        this.label = label;
    }

    // ---------------------------------------------------------------
    //  Permission checks
    // ---------------------------------------------------------------

    /** Admins can manage users (create, edit roles, delete). */
    public boolean canManageUsers() { return this == ADMIN; }

    /** Admins can update any request status; users cannot. */
    public boolean canUpdateAnyRequest() { return this == ADMIN; }

    /** Admins can delete any record; users cannot. */
    public boolean canDeleteRecords() { return this == ADMIN; }

    /** Admins can view the activity log. */
    public boolean canViewActivityLog() { return this == ADMIN; }

    /** Both roles can create blood requests. */
    public boolean canCreateRequest() { return true; }

    /** Both roles can register as donors. */
    public boolean canRegisterAsDonor() { return true; }

    // ---------------------------------------------------------------
    //  Getters & Factory
    // ---------------------------------------------------------------

    /** Database / display label. */
    public String getLabel() { return label; }

    /**
     * Resolves a label (e.g. "admin", "user") to the enum constant.
     *
     * @param label  case-insensitive role label
     * @return       matching UserRole
     * @throws IllegalArgumentException if the label is unknown
     */
    public static UserRole fromString(String label) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Role cannot be null or blank.");
        }
        for (UserRole r : values()) {
            if (r.label.equalsIgnoreCase(label.trim())) {
                return r;
            }
        }
        throw new IllegalArgumentException("Unknown role: '" + label + "'");
    }

    /** Returns all labels as a String array. */
    public static String[] allLabels() {
        UserRole[] roles = values();
        String[] labels = new String[roles.length];
        for (int i = 0; i < roles.length; i++) {
            labels[i] = roles[i].label;
        }
        return labels;
    }

    @Override
    public String toString() {
        return label;
    }
}
