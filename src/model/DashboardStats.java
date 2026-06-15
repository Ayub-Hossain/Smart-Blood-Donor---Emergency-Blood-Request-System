package model;

import java.util.Map;

/**
 * DashboardStats – Immutable snapshot of system statistics.
 *
 * Uses Java {@code record} for concise, immutable data carriers
 * with auto-generated equals, hashCode, toString, and accessors.
 *
 * Java features: record, Map, compact data class.
 */
public record DashboardStats(
    int totalDonors,
    int availableDonors,
    int totalRequests,
    int pendingRequests,
    Map<BloodGroup, Integer> donorsByGroup
) {
    /**
     * Returns the percentage of donors that are currently available.
     */
    public double availabilityPercentage() {
        if (totalDonors == 0) return 0.0;
        return (availableDonors * 100.0) / totalDonors;
    }

    /**
     * Returns the percentage of requests that are still pending.
     */
    public double pendingPercentage() {
        if (totalRequests == 0) return 0.0;
        return (pendingRequests * 100.0) / totalRequests;
    }
}
