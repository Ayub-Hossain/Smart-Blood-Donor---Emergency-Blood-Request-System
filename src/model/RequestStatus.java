package model;

import java.awt.Color;
import java.util.*;

/**
 * RequestStatus – Type-safe enum for blood request lifecycle states.
 *
 * Encodes valid state transitions so the service layer can enforce
 * "Pending → Fulfilled" but reject "Cancelled → Fulfilled", etc.
 *
 * Java features: enum with Set-based transition rules, Color association.
 */
public enum RequestStatus {

    PENDING   ("Pending",   new Color(230, 160, 30)),
    FULFILLED ("Fulfilled", new Color(39, 174, 96)),
    CANCELLED ("Cancelled", new Color(231, 76, 60));

    private final String label;
    private final Color  displayColor;

    /** Lazily initialised valid transition targets. */
    private Set<RequestStatus> validTransitions;

    RequestStatus(String label, Color displayColor) {
        this.label        = label;
        this.displayColor = displayColor;
    }

    // ---------------------------------------------------------------
    //  State-transition rules
    // ---------------------------------------------------------------

    static {
        PENDING  .validTransitions = Collections.unmodifiableSet(EnumSet.of(FULFILLED, CANCELLED));
        FULFILLED.validTransitions = Collections.unmodifiableSet(EnumSet.noneOf(RequestStatus.class));
        CANCELLED.validTransitions = Collections.unmodifiableSet(EnumSet.noneOf(RequestStatus.class));
    }

    /**
     * Checks whether this status can transition to the given target status.
     *
     * @param target  the desired next status
     * @return true if the transition is allowed
     */
    public boolean canTransitionTo(RequestStatus target) {
        return validTransitions.contains(target);
    }

    /** Returns the set of statuses this status can transition to. */
    public Set<RequestStatus> getValidTransitions() {
        return validTransitions;
    }

    // ---------------------------------------------------------------
    //  Getters
    // ---------------------------------------------------------------

    /** Human-readable label for DB and UI display. */
    public String getLabel() { return label; }

    /** UI colour associated with this status. */
    public Color getDisplayColor() { return displayColor; }

    // ---------------------------------------------------------------
    //  Static factory
    // ---------------------------------------------------------------

    public static RequestStatus fromString(String label) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Status cannot be null or blank.");
        }
        for (RequestStatus rs : values()) {
            if (rs.label.equalsIgnoreCase(label.trim())) {
                return rs;
            }
        }
        throw new IllegalArgumentException("Unknown request status: '" + label + "'");
    }

    /** Returns all labels as a String array (useful for combo boxes). */
    public static String[] allLabels() {
        RequestStatus[] statuses = values();
        String[] labels = new String[statuses.length];
        for (int i = 0; i < statuses.length; i++) {
            labels[i] = statuses[i].label;
        }
        return labels;
    }

    @Override
    public String toString() {
        return label;
    }
}
