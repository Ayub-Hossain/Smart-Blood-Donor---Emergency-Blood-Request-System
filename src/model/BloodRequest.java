package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * BloodRequest – domain model representing an emergency blood request.
 *
 * Fields map directly to the `blood_requests` table columns.
 */
public class BloodRequest {

    // Status constants
    public static final String STATUS_PENDING   = "Pending";
    public static final String STATUS_FULFILLED = "Fulfilled";
    public static final String STATUS_CANCELLED = "Cancelled";

    // Urgency constants
    public static final String URGENCY_CRITICAL = "Critical";
    public static final String URGENCY_HIGH     = "High";
    public static final String URGENCY_MEDIUM   = "Medium";
    public static final String URGENCY_LOW      = "Low";

    private int       id;
    private String    patientName;
    private String    bloodGroup;
    private String    hospitalName;
    private String    contactPhone;
    private LocalDate requiredDate;
    private String    urgencyLevel;
    private String    status;
    private String    notes;
    private int       requestedBy;      // FK → users.id
    private String    requestedByName;  // joined field for display
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ---------------------------------------------------------------
    //  Constructors
    // ---------------------------------------------------------------

    public BloodRequest() {}

    public BloodRequest(String patientName, String bloodGroup, String hospitalName,
                        String contactPhone, LocalDate requiredDate,
                        String urgencyLevel, String notes, int requestedBy) {
        this.patientName  = patientName;
        this.bloodGroup   = bloodGroup;
        this.hospitalName = hospitalName;
        this.contactPhone = contactPhone;
        this.requiredDate = requiredDate;
        this.urgencyLevel = urgencyLevel;
        this.notes        = notes;
        this.requestedBy  = requestedBy;
        this.status       = STATUS_PENDING;
    }

    // ---------------------------------------------------------------
    //  Getters & Setters
    // ---------------------------------------------------------------

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public String getPatientName()              { return patientName; }
    public void setPatientName(String v)        { this.patientName = v; }

    public String getBloodGroup()               { return bloodGroup; }
    public void setBloodGroup(String v)         { this.bloodGroup = v; }

    public String getHospitalName()             { return hospitalName; }
    public void setHospitalName(String v)       { this.hospitalName = v; }

    public String getContactPhone()             { return contactPhone; }
    public void setContactPhone(String v)       { this.contactPhone = v; }

    public LocalDate getRequiredDate()          { return requiredDate; }
    public void setRequiredDate(LocalDate v)    { this.requiredDate = v; }

    public String getUrgencyLevel()             { return urgencyLevel; }
    public void setUrgencyLevel(String v)       { this.urgencyLevel = v; }

    public String getStatus()                   { return status; }
    public void setStatus(String v)             { this.status = v; }

    public String getNotes()                    { return notes; }
    public void setNotes(String v)              { this.notes = v; }

    public int getRequestedBy()                 { return requestedBy; }
    public void setRequestedBy(int v)           { this.requestedBy = v; }

    public String getRequestedByName()          { return requestedByName; }
    public void setRequestedByName(String v)    { this.requestedByName = v; }

    public LocalDateTime getCreatedAt()         { return createdAt; }
    public void setCreatedAt(LocalDateTime v)   { this.createdAt = v; }

    public LocalDateTime getUpdatedAt()         { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v)   { this.updatedAt = v; }

    // ---------------------------------------------------------------
    //  Utility
    // ---------------------------------------------------------------

    public boolean isPending()   { return STATUS_PENDING.equals(status); }
    public boolean isFulfilled() { return STATUS_FULFILLED.equals(status); }
    public boolean isCritical()  { return URGENCY_CRITICAL.equals(urgencyLevel); }

    @Override
    public String toString() {
        return "BloodRequest{id=" + id + ", patient='" + patientName +
               "', blood='" + bloodGroup + "', status='" + status + "'}";
    }
}
