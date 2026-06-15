package model;

import java.awt.Color;

/**
 * UrgencyLevel – Type-safe enum for blood request urgency.
 *
 * Each level carries a numeric priority (lower = more urgent)
 * and a UI display colour for rendering in tables and badges.
 *
 * Java features: enum with fields, Comparable ordering, utility methods.
 */
public enum UrgencyLevel {

    CRITICAL(1, "Critical", new Color(231, 76, 60)),
    HIGH    (2, "High",     new Color(230, 160, 30)),
    MEDIUM  (3, "Medium",   new Color(52, 152, 219)),
    LOW     (4, "Low",      new Color(39, 174, 96));

    private final int    priority;
    private final String label;
    private final Color  displayColor;

    UrgencyLevel(int priority, String label, Color displayColor) {
        this.priority     = priority;
        this.label        = label;
        this.displayColor = displayColor;
    }

    // ---------------------------------------------------------------
    //  Getters
    // ---------------------------------------------------------------

    /** Lower value = higher urgency. */
    public int getPriority() { return priority; }

    /** Human-readable label for DB and UI display. */
    public String getLabel() { return label; }

    /** UI colour associated with this urgency level. */
    public Color getDisplayColor() { return displayColor; }

    // ---------------------------------------------------------------
    //  Static factory
    // ---------------------------------------------------------------

    /**
     * Resolves a display label (e.g. "Critical") to the enum constant.
     *
     * @param label  case-insensitive label
     * @return       matching UrgencyLevel
     * @throws IllegalArgumentException if the label is unknown
     */
    public static UrgencyLevel fromString(String label) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Urgency level cannot be null or blank.");
        }
        for (UrgencyLevel ul : values()) {
            if (ul.label.equalsIgnoreCase(label.trim())) {
                return ul;
            }
        }
        throw new IllegalArgumentException("Unknown urgency level: '" + label + "'");
    }

    /** Returns all labels as a String array (useful for combo boxes). */
    public static String[] allLabels() {
        UrgencyLevel[] levels = values();
        String[] labels = new String[levels.length];
        for (int i = 0; i < levels.length; i++) {
            labels[i] = levels[i].label;
        }
        return labels;
    }

    @Override
    public String toString() {
        return label;
    }
}
