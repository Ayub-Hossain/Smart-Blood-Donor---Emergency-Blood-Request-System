package service;

import dao.DAOException;
import dao.DonorDAO;
import model.BloodGroup;
import model.Donor;
import util.AppLogger;

import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * DonorService – Business logic layer for donor operations.
 *
 * Validates input, enforces domain rules, and delegates
 * persistence to {@link DonorDAO}.
 *
 * Enhanced with:
 *   • BloodGroup enum integration
 *   • Activity logging
 *   • Blood group distribution stats
 *   • Stream API usage
 */
public class DonorService {

    private static final Logger LOG = AppLogger.get();

    private final DonorDAO           donorDAO   = new DonorDAO();
    private final ActivityLogService logService = new ActivityLogService();

    // ---------------------------------------------------------------
    //  Constants
    // ---------------------------------------------------------------
    public static final String[] BLOOD_GROUPS = BloodGroup.allLabels();

    // ---------------------------------------------------------------
    //  Create
    // ---------------------------------------------------------------

    /**
     * Validates and adds a new donor.
     *
     * @return generated donor id
     * @throws ServiceException if validation fails or DB error occurs
     */
    public int addDonor(String fullName, String bloodGroup, int age,
                        String phone, String email, String address,
                        String lastDonationDateStr, boolean available,
                        Integer userId) throws ServiceException {
        validateDonorFields(fullName, bloodGroup, age, phone, email);

        // Validate blood group using enum
        BloodGroup bg = parseBloodGroup(bloodGroup);

        Donor donor = new Donor(fullName.trim(), bg.getLabel(), age,
                                phone.trim(),
                                email != null ? email.trim() : "",
                                address != null ? address.trim() : "");
        donor.setAvailable(available);
        donor.setUserId(userId);
        if (lastDonationDateStr != null && !lastDonationDateStr.isBlank()) {
            donor.setLastDonationDate(LocalDate.parse(lastDonationDateStr));
        }
        try {
            int id = donorDAO.add(donor);
            LOG.info("Donor added: " + fullName + " (" + bg + ") id=" + id);
            if (userId != null) {
                logService.logDonorAction(userId, "DONOR_ADDED",
                    "Added donor: " + fullName + " (" + bg + ")", id);
            }
            return id;
        } catch (DAOException e) {
            throw new ServiceException("Failed to add donor: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Read
    // ---------------------------------------------------------------

    /** Returns all donors. */
    public List<Donor> getAllDonors() throws ServiceException {
        try {
            return donorDAO.getAll();
        } catch (DAOException e) {
            throw new ServiceException("Failed to load donors: " + e.getMessage(), e);
        }
    }

    /**
     * Searches available donors by blood group.
     * Pass null or empty string to list ALL available donors.
     */
    public List<Donor> searchByBloodGroup(String bloodGroup) throws ServiceException {
        try {
            return donorDAO.searchByBloodGroup(bloodGroup);
        } catch (DAOException e) {
            throw new ServiceException("Search failed: " + e.getMessage(), e);
        }
    }

    /** Full-text keyword search. */
    public List<Donor> search(String keyword) throws ServiceException {
        if (keyword == null || keyword.isBlank())
            return getAllDonors();
        try {
            return donorDAO.search(keyword.trim());
        } catch (DAOException e) {
            throw new ServiceException("Search failed: " + e.getMessage(), e);
        }
    }

    /** Finds a donor by id. */
    public Donor findById(int id) throws ServiceException {
        try {
            return donorDAO.findById(id);
        } catch (DAOException e) {
            throw new ServiceException("Find donor failed: " + e.getMessage(), e);
        }
    }

    /** Returns count of available donors (for dashboard). */
    public int countAvailable() throws ServiceException {
        try { return donorDAO.countAvailable(); }
        catch (DAOException e) { throw new ServiceException(e.getMessage(), e); }
    }

    /** Returns total donors (for dashboard). */
    public int countAll() throws ServiceException {
        try { return donorDAO.countAll(); }
        catch (DAOException e) { throw new ServiceException(e.getMessage(), e); }
    }

    /**
     * Returns a map of blood group → count of available donors.
     * Used for the dashboard distribution chart.
     */
    public Map<BloodGroup, Integer> getDonorDistribution() throws ServiceException {
        Map<BloodGroup, Integer> map = new EnumMap<>(BloodGroup.class);
        try {
            for (BloodGroup bg : BloodGroup.values()) {
                List<Donor> donors = donorDAO.searchByBloodGroup(bg.getLabel());
                map.put(bg, donors.size());
            }
        } catch (DAOException e) {
            throw new ServiceException("Failed to get distribution: " + e.getMessage(), e);
        }
        return map;
    }

    // ---------------------------------------------------------------
    //  Update
    // ---------------------------------------------------------------

    /**
     * Validates and updates an existing donor record.
     *
     * @param donor  Donor with id set and updated fields
     */
    public void updateDonor(Donor donor) throws ServiceException {
        validateDonorFields(donor.getFullName(), donor.getBloodGroup(),
                            donor.getAge(), donor.getPhone(), donor.getEmail());
        try {
            boolean updated = donorDAO.update(donor);
            if (!updated) throw new ServiceException("Donor not found or no change made.");
            LOG.info("Donor updated: id=" + donor.getId());
        } catch (DAOException e) {
            throw new ServiceException("Update failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Delete
    // ---------------------------------------------------------------

    /** Permanently removes a donor record. */
    public void deleteDonor(int id) throws ServiceException {
        try {
            boolean deleted = donorDAO.delete(id);
            if (!deleted) throw new ServiceException("Donor not found.");
            LOG.info("Donor deleted: id=" + id);
        } catch (DAOException e) {
            throw new ServiceException("Delete failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Private validation
    // ---------------------------------------------------------------

    private void validateDonorFields(String fullName, String bloodGroup,
                                     int age, String phone, String email)
            throws ServiceException {
        if (fullName == null || fullName.isBlank())
            throw new ServiceException("Donor name is required.");
        if (bloodGroup == null || bloodGroup.isBlank())
            throw new ServiceException("Blood group is required.");
        if (age < 18 || age > 65)
            throw new ServiceException("Donor age must be between 18 and 65.");
        if (phone == null || phone.isBlank())
            throw new ServiceException("Phone number is required.");
        if (!phone.matches("^[0-9+\\-() ]{7,20}$"))
            throw new ServiceException("Enter a valid phone number.");
        if (email != null && !email.isBlank() &&
            !email.matches("^[\\w.%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$"))
            throw new ServiceException("Enter a valid email address.");
    }

    private BloodGroup parseBloodGroup(String label) throws ServiceException {
        try {
            return BloodGroup.fromString(label);
        } catch (IllegalArgumentException e) {
            throw new ServiceException("Invalid blood group: " + label);
        }
    }
}
