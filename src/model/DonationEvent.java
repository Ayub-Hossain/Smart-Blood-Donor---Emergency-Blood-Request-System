package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DonationEvent – Immutable record representing a single blood donation.
 *
 * Java features: record with compact constructor validation.
 */
public record DonationEvent(
    int id,
    int donorId,
    String donorName,
    BloodGroup bloodGroup,
    LocalDate donationDate,
    String location,
    String notes,
    LocalDateTime createdAt
) {
    /**
     * Compact constructor – validates required fields.
     */
    public DonationEvent {
        if (donorId <= 0) throw new IllegalArgumentException("Donor ID must be positive.");
        if (donationDate == null) throw new IllegalArgumentException("Donation date is required.");
    }
}
