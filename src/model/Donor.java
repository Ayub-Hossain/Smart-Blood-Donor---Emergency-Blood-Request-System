package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Donor – domain model representing a blood donor profile.
 *
 * Fields map directly to the `donors` table columns.
 */
public class Donor {

    private int        id;
    private String     fullName;
    private String     bloodGroup;     // A+, A-, B+, B-, AB+, AB-, O+, O-
    private int        age;
    private String     phone;
    private String     email;
    private String     address;
    private LocalDate  lastDonationDate;
    private boolean    available;
    private Integer    userId;         // nullable FK → users.id
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ---------------------------------------------------------------
    //  Constructors
    // ---------------------------------------------------------------

    public Donor() {}

    public Donor(String fullName, String bloodGroup, int age,
                 String phone, String email, String address) {
        this.fullName   = fullName;
        this.bloodGroup = bloodGroup;
        this.age        = age;
        this.phone      = phone;
        this.email      = email;
        this.address    = address;
        this.available  = true;
    }

    // ---------------------------------------------------------------
    //  Getters & Setters
    // ---------------------------------------------------------------

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public String getFullName()                 { return fullName; }
    public void setFullName(String v)           { this.fullName = v; }

    public String getBloodGroup()               { return bloodGroup; }
    public void setBloodGroup(String v)         { this.bloodGroup = v; }

    public int getAge()                         { return age; }
    public void setAge(int v)                   { this.age = v; }

    public String getPhone()                    { return phone; }
    public void setPhone(String v)              { this.phone = v; }

    public String getEmail()                    { return email; }
    public void setEmail(String v)              { this.email = v; }

    public String getAddress()                  { return address; }
    public void setAddress(String v)            { this.address = v; }

    public LocalDate getLastDonationDate()      { return lastDonationDate; }
    public void setLastDonationDate(LocalDate v){ this.lastDonationDate = v; }

    public boolean isAvailable()                { return available; }
    public void setAvailable(boolean v)         { this.available = v; }

    public Integer getUserId()                  { return userId; }
    public void setUserId(Integer v)            { this.userId = v; }

    public LocalDateTime getCreatedAt()         { return createdAt; }
    public void setCreatedAt(LocalDateTime v)   { this.createdAt = v; }

    public LocalDateTime getUpdatedAt()         { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v)   { this.updatedAt = v; }

    // ---------------------------------------------------------------
    //  Utility
    // ---------------------------------------------------------------

    public String getAvailabilityStatus() {
        return available ? "Available" : "Not Available";
    }

    @Override
    public String toString() {
        return "Donor{id=" + id + ", name='" + fullName +
               "', blood='" + bloodGroup + "', available=" + available + "}";
    }
}
