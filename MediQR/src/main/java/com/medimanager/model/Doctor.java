package com.medimanager.model;

/**
 * Minimal doctor model used by the prescription form.
 */
public class Doctor {

    private String rpps;
    private String lastName;
    private String firstName;
    private String specialty;
    private String phone;
    private String email;
    private boolean active;
    private InactivationReason inactivationReason;

    public String getRpps() {
        return rpps;
    }

    public void setRpps(String rpps) {
        this.rpps = rpps;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public InactivationReason getInactivationReason() {
        return inactivationReason;
    }

    public void setInactivationReason(InactivationReason inactivationReason) {
        this.inactivationReason = inactivationReason;
    }

    public String getDisplayName() {
        String fullName = ((firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName)).trim();
        if (specialty == null || specialty.isBlank()) {
            return fullName + " (" + rpps + ")";
        }
        return fullName + " - " + specialty + " (" + rpps + ")";
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
