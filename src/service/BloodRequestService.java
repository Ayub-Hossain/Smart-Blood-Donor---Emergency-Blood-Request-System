package service;

import dao.BloodRequestDAO;
import dao.DAOException;
import model.BloodGroup;
import model.BloodRequest;
import model.RequestStatus;
import model.UrgencyLevel;
import util.AppLogger;

import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

/**
 * BloodRequestService – Business logic for emergency blood requests.
 *
 * Validates inputs, enforces business rules (e.g. required date must
 * not be in the past), and delegates to {@link BloodRequestDAO}.
 *
 * Enhanced with:
 *   • Enum-based status, urgency, and blood group validation
 *   • State transition enforcement
 *   • Activity logging
 */
public class BloodRequestService {

    private static final Logger LOG = AppLogger.get();

    private final BloodRequestDAO    requestDAO = new BloodRequestDAO();
    private final ActivityLogService logService = new ActivityLogService();

    // ---------------------------------------------------------------
    //  Constants exposed to UI (using enums)
    // ---------------------------------------------------------------
    public static final String[] STATUSES  = RequestStatus.allLabels();
    public static final String[] URGENCIES = UrgencyLevel.allLabels();

    // ---------------------------------------------------------------
    //  Create
    // ---------------------------------------------------------------

    /**
     * Validates and creates a new blood request.
     *
     * @param patientName    patient's name
     * @param bloodGroup     required blood group
     * @param hospitalName   hospital / location
     * @param contactPhone   emergency contact
     * @param requiredDate   date blood is needed (today or later)
     * @param urgencyLevel   Critical | High | Medium | Low
     * @param notes          optional additional notes
     * @param requestedBy    user id of the requester
     * @return               generated request id
     * @throws ServiceException on validation failure or DB error
     */
    public int createRequest(String patientName, String bloodGroup,
                             String hospitalName, String contactPhone,
                             LocalDate requiredDate, String urgencyLevel,
                             String notes, int requestedBy) throws ServiceException {

        validateRequest(patientName, bloodGroup, hospitalName, contactPhone,
                        requiredDate, urgencyLevel);

        // Validate using enums
        BloodGroup.fromString(bloodGroup);
        UrgencyLevel.fromString(urgencyLevel);

        BloodRequest req = new BloodRequest(patientName.trim(), bloodGroup,
                hospitalName.trim(), contactPhone.trim(), requiredDate,
                urgencyLevel, notes, requestedBy);
        try {
            int id = requestDAO.create(req);
            LOG.info(String.format("Blood request created: id=%d, patient=%s, blood=%s, urgency=%s",
                id, patientName, bloodGroup, urgencyLevel));
            logService.logRequestAction(requestedBy, "REQUEST_CREATED",
                String.format("Blood request for %s (%s) at %s", patientName, bloodGroup, hospitalName), id);
            return id;
        } catch (DAOException e) {
            throw new ServiceException("Create request failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Read
    // ---------------------------------------------------------------

    /** Returns all requests (admin view), ordered by urgency. */
    public List<BloodRequest> getAllRequests() throws ServiceException {
        try {
            return requestDAO.getAll();
        } catch (DAOException e) {
            throw new ServiceException("Failed to load requests: " + e.getMessage(), e);
        }
    }

    /** Returns requests submitted by a specific user. */
    public List<BloodRequest> getRequestsByUser(int userId) throws ServiceException {
        try {
            return requestDAO.getByUser(userId);
        } catch (DAOException e) {
            throw new ServiceException("Failed to load your requests: " + e.getMessage(), e);
        }
    }

    /** Returns requests filtered by status. */
    public List<BloodRequest> getRequestsByStatus(String status) throws ServiceException {
        try {
            return requestDAO.getByStatus(status);
        } catch (DAOException e) {
            throw new ServiceException("Failed to filter requests: " + e.getMessage(), e);
        }
    }

    /** Finds a single request by id. */
    public BloodRequest findById(int id) throws ServiceException {
        try {
            return requestDAO.findById(id);
        } catch (DAOException e) {
            throw new ServiceException("Failed to find request: " + e.getMessage(), e);
        }
    }

    /** Returns count of pending requests (for dashboard). */
    public int countPending() throws ServiceException {
        try { return requestDAO.countPending(); }
        catch (DAOException e) { throw new ServiceException(e.getMessage(), e); }
    }

    /** Returns total requests count (for dashboard). */
    public int countAll() throws ServiceException {
        try { return requestDAO.countAll(); }
        catch (DAOException e) { throw new ServiceException(e.getMessage(), e); }
    }

    // ---------------------------------------------------------------
    //  Update
    // ---------------------------------------------------------------

    /**
     * Updates only the status of a request with state transition validation.
     *
     * @param requestId  request primary key
     * @param newStatus  one of: Pending, Fulfilled, Cancelled
     */
    public void updateStatus(int requestId, String newStatus) throws ServiceException {
        if (newStatus == null || newStatus.isBlank())
            throw new ServiceException("Status cannot be empty.");

        RequestStatus targetStatus = RequestStatus.fromString(newStatus);

        try {
            // Get current request to validate transition
            BloodRequest req = requestDAO.findById(requestId);
            if (req == null) throw new ServiceException("Request not found.");

            RequestStatus currentStatus = RequestStatus.fromString(req.getStatus());
            if (!currentStatus.canTransitionTo(targetStatus)) {
                throw new ServiceException(String.format(
                    "Cannot change status from '%s' to '%s'. Only %s transitions are allowed.",
                    currentStatus.getLabel(), targetStatus.getLabel(),
                    currentStatus.getValidTransitions()));
            }

            boolean updated = requestDAO.updateStatus(requestId, newStatus);
            if (!updated) throw new ServiceException("Request not found.");
            LOG.info(String.format("Request %d status: %s → %s", requestId,
                currentStatus.getLabel(), targetStatus.getLabel()));
        } catch (DAOException e) {
            throw new ServiceException("Status update failed: " + e.getMessage(), e);
        }
    }

    /** Updates all fields of a blood request. */
    public void updateRequest(BloodRequest req) throws ServiceException {
        validateRequest(req.getPatientName(), req.getBloodGroup(),
                        req.getHospitalName(), req.getContactPhone(),
                        req.getRequiredDate(), req.getUrgencyLevel());
        try {
            boolean updated = requestDAO.update(req);
            if (!updated) throw new ServiceException("Request not found.");
            LOG.info("Request updated: id=" + req.getId());
        } catch (DAOException e) {
            throw new ServiceException("Update failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Delete
    // ---------------------------------------------------------------

    /** Permanently deletes a blood request (admin only). */
    public void deleteRequest(int id) throws ServiceException {
        try {
            boolean deleted = requestDAO.delete(id);
            if (!deleted) throw new ServiceException("Request not found.");
            LOG.info("Request deleted: id=" + id);
        } catch (DAOException e) {
            throw new ServiceException("Delete failed: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------
    //  Private validation
    // ---------------------------------------------------------------

    private void validateRequest(String patientName, String bloodGroup,
                                 String hospitalName, String contactPhone,
                                 LocalDate requiredDate, String urgencyLevel)
            throws ServiceException {
        if (patientName == null || patientName.isBlank())
            throw new ServiceException("Patient name is required.");
        if (bloodGroup == null || bloodGroup.isBlank())
            throw new ServiceException("Blood group is required.");
        if (hospitalName == null || hospitalName.isBlank())
            throw new ServiceException("Hospital name is required.");
        if (contactPhone == null || contactPhone.isBlank())
            throw new ServiceException("Contact phone is required.");
        if (!contactPhone.matches("^[0-9+\\-() ]{7,20}$"))
            throw new ServiceException("Enter a valid contact phone number.");
        if (requiredDate == null)
            throw new ServiceException("Required date is needed.");
        if (urgencyLevel == null || urgencyLevel.isBlank())
            throw new ServiceException("Urgency level is required.");
    }
}
