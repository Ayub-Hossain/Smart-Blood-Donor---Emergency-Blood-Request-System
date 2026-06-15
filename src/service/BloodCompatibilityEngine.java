package service;

import dao.DAOException;
import dao.DonorDAO;
import model.BloodGroup;
import model.Donor;
import util.AppLogger;

import java.util.*;
import java.util.stream.Collectors;

/**
 * BloodCompatibilityEngine – Smart donor-patient matching system.
 *
 * Uses the ABO/Rh compatibility rules encoded in {@link BloodGroup}
 * to find compatible donors for a patient's blood group.
 *
 * Java features: Collections, Stream API, EnumMap, static utility methods.
 */
public final class BloodCompatibilityEngine {

    private final DonorDAO donorDAO = new DonorDAO();

    // Private constructor for static utility usage – also allows instance methods
    // for queries that need the DAO.

    // ---------------------------------------------------------------
    //  Static compatibility queries
    // ---------------------------------------------------------------

    /**
     * Returns all blood groups that can donate to the given patient group.
     *
     * @param patientGroup  the patient's blood group
     * @return              unmodifiable set of compatible donor groups
     */
    public static Set<BloodGroup> getCompatibleDonorGroups(BloodGroup patientGroup) {
        return patientGroup.getCompatibleDonors();
    }

    /**
     * Checks whether a donor with one blood group can donate to a
     * patient with another blood group.
     *
     * @param donorGroup    the donor's blood group
     * @param patientGroup  the patient's blood group
     * @return              true if compatible
     */
    public static boolean canDonate(BloodGroup donorGroup, BloodGroup patientGroup) {
        return patientGroup.canReceiveFrom(donorGroup);
    }

    /**
     * Returns all blood groups that a donor with the given group
     * can donate TO (inverse of compatibility).
     *
     * @param donorGroup  the donor's blood group
     * @return            set of patient groups this donor can serve
     */
    public static Set<BloodGroup> canDonateTo(BloodGroup donorGroup) {
        Set<BloodGroup> result = EnumSet.noneOf(BloodGroup.class);
        for (BloodGroup patient : BloodGroup.values()) {
            if (patient.canReceiveFrom(donorGroup)) {
                result.add(patient);
            }
        }
        return Collections.unmodifiableSet(result);
    }

    // ---------------------------------------------------------------
    //  Instance methods (require DAO access)
    // ---------------------------------------------------------------

    /**
     * Finds all available donors whose blood group is compatible
     * with the given patient blood group.
     *
     * @param patientGroup  the patient's blood group
     * @return              list of compatible, available donors
     * @throws ServiceException on database errors
     */
    public List<Donor> findMatchingDonors(BloodGroup patientGroup) throws ServiceException {
        Set<BloodGroup> compatible = patientGroup.getCompatibleDonors();
        List<Donor> result = new ArrayList<>();
        try {
            for (BloodGroup bg : compatible) {
                List<Donor> donors = donorDAO.searchByBloodGroup(bg.getLabel());
                result.addAll(donors);
            }
        } catch (DAOException e) {
            throw new ServiceException("Failed to find matching donors: " + e.getMessage(), e);
        }

        AppLogger.get().info(String.format(
            "Found %d compatible donors for blood group %s", result.size(), patientGroup));

        return result;
    }

    /**
     * Returns a compatibility summary showing how many available donors
     * exist for each blood group.
     *
     * @return  map of BloodGroup → count of available donors
     * @throws ServiceException on database errors
     */
    public Map<BloodGroup, Integer> getDonorAvailabilityMap() throws ServiceException {
        Map<BloodGroup, Integer> map = new EnumMap<>(BloodGroup.class);
        try {
            for (BloodGroup bg : BloodGroup.values()) {
                List<Donor> donors = donorDAO.searchByBloodGroup(bg.getLabel());
                map.put(bg, donors.size());
            }
        } catch (DAOException e) {
            throw new ServiceException("Failed to build availability map: " + e.getMessage(), e);
        }
        return map;
    }

    /**
     * Formats a human-readable compatibility report for a patient's blood group.
     *
     * @param patientGroup  the patient's blood group
     * @return              formatted string with compatible groups and available counts
     */
    public String formatCompatibilityReport(BloodGroup patientGroup) throws ServiceException {
        List<Donor> matches = findMatchingDonors(patientGroup);

        StringBuilder sb = new StringBuilder();
        sb.append("═══ Blood Compatibility Report ═══\n");
        sb.append("Patient Blood Group: ").append(patientGroup.getLabel()).append("\n\n");

        sb.append("Compatible Donor Groups: ");
        sb.append(patientGroup.getCompatibleDonors().stream()
            .map(BloodGroup::getLabel)
            .collect(Collectors.joining(", ")));
        sb.append("\n\n");

        sb.append("Available Matching Donors: ").append(matches.size()).append("\n");
        sb.append("───────────────────────────────\n");

        // Group matches by blood group
        Map<String, List<Donor>> grouped = matches.stream()
            .collect(Collectors.groupingBy(Donor::getBloodGroup));

        for (Map.Entry<String, List<Donor>> entry : grouped.entrySet()) {
            sb.append("\n[").append(entry.getKey()).append("] — ")
              .append(entry.getValue().size()).append(" donor(s):\n");
            for (Donor d : entry.getValue()) {
                sb.append("  • ").append(d.getFullName())
                  .append(" (").append(d.getPhone()).append(")")
                  .append(d.getAddress() != null ? " – " + d.getAddress() : "")
                  .append("\n");
            }
        }

        if (matches.isEmpty()) {
            sb.append("\n⚠ No available donors found for this blood group.\n");
        }

        return sb.toString();
    }
}
