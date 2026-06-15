package model;

import java.util.*;

/**
 * BloodGroup – Type-safe enum representing the eight ABO/Rh blood groups.
 *
 * Each constant carries its display label and a pre-computed set of
 * compatible donor groups (who can donate TO this group).
 *
 * Java features demonstrated:
 *   • Enum with fields, constructors, and methods
 *   • EnumSet for efficient set operations
 *   • Static factory method (fromString)
 *   • Immutable collections via Collections.unmodifiableSet
 */
public enum BloodGroup {

    A_POS ("A+"),
    A_NEG ("A-"),
    B_POS ("B+"),
    B_NEG ("B-"),
    AB_POS("AB+"),
    AB_NEG("AB-"),
    O_POS ("O+"),
    O_NEG ("O-");

    // ---------------------------------------------------------------
    //  Fields
    // ---------------------------------------------------------------

    private final String label;

    /** Lazily initialised compatible-donor set (see static block below). */
    private Set<BloodGroup> compatibleDonors;

    // ---------------------------------------------------------------
    //  Constructor
    // ---------------------------------------------------------------

    BloodGroup(String label) {
        this.label = label;
    }

    // ---------------------------------------------------------------
    //  Compatibility map  (initialised once in a static block)
    // ---------------------------------------------------------------

    static {
        A_POS .compatibleDonors = Collections.unmodifiableSet(EnumSet.of(A_POS, A_NEG, O_POS, O_NEG));
        A_NEG .compatibleDonors = Collections.unmodifiableSet(EnumSet.of(A_NEG, O_NEG));
        B_POS .compatibleDonors = Collections.unmodifiableSet(EnumSet.of(B_POS, B_NEG, O_POS, O_NEG));
        B_NEG .compatibleDonors = Collections.unmodifiableSet(EnumSet.of(B_NEG, O_NEG));
        AB_POS.compatibleDonors = Collections.unmodifiableSet(EnumSet.allOf(BloodGroup.class));  // Universal recipient
        AB_NEG.compatibleDonors = Collections.unmodifiableSet(EnumSet.of(A_NEG, B_NEG, AB_NEG, O_NEG));
        O_POS .compatibleDonors = Collections.unmodifiableSet(EnumSet.of(O_POS, O_NEG));
        O_NEG .compatibleDonors = Collections.unmodifiableSet(EnumSet.of(O_NEG));               // Universal donor
    }

    // ---------------------------------------------------------------
    //  Public API
    // ---------------------------------------------------------------

    /** Returns the human-readable label, e.g. "A+", "O-". */
    public String getLabel() {
        return label;
    }

    /**
     * Returns the set of blood groups that can safely donate to this group.
     * E.g. {@code AB_POS.getCompatibleDonors()} returns all eight groups.
     */
    public Set<BloodGroup> getCompatibleDonors() {
        return compatibleDonors;
    }

    /**
     * Checks whether a donor with the given blood group can donate
     * to a patient with this blood group.
     *
     * @param donorGroup  the potential donor's blood group
     * @return true if the donation is ABO/Rh compatible
     */
    public boolean canReceiveFrom(BloodGroup donorGroup) {
        return compatibleDonors.contains(donorGroup);
    }

    /** O- is the universal donor (can donate to everyone). */
    public boolean isUniversalDonor() {
        return this == O_NEG;
    }

    /** AB+ is the universal recipient (can receive from everyone). */
    public boolean isUniversalRecipient() {
        return this == AB_POS;
    }

    /** Returns true if this blood group is Rh-positive. */
    public boolean isRhPositive() {
        return label.endsWith("+");
    }

    // ---------------------------------------------------------------
    //  Static factory
    // ---------------------------------------------------------------

    /**
     * Resolves a display label (e.g. "A+", "O-") to the corresponding enum constant.
     *
     * @param label  case-sensitive label such as "AB+"
     * @return       the matching BloodGroup
     * @throws IllegalArgumentException if the label is unknown
     */
    public static BloodGroup fromString(String label) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Blood group label cannot be null or blank.");
        }
        for (BloodGroup bg : values()) {
            if (bg.label.equals(label.trim())) {
                return bg;
            }
        }
        throw new IllegalArgumentException("Unknown blood group: '" + label + "'");
    }

    /** Returns all labels as a String array (useful for combo boxes). */
    public static String[] allLabels() {
        BloodGroup[] groups = values();
        String[] labels = new String[groups.length];
        for (int i = 0; i < groups.length; i++) {
            labels[i] = groups[i].label;
        }
        return labels;
    }

    @Override
    public String toString() {
        return label;
    }
}
