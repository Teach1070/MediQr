package com.medimanager.model;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

/**
 * Represents a patient in the MediQR system.
 * 
 * This class models a patient with their personal information
 * and medical history. The Social Security Number (SSN) is used
 * as the unique identifier (primary key in database).
 * 
 * @author Adem
 * @version 1.0
 * @see Prescription
 */
public class Patient {
    
    // Primary key - Social Security Number (15 digits in France)
    private String socialSecurityNumber;
    
    // Personal information
    private String lastName;
    private String firstName;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private String address;
    
    // Default constructor - needed for frameworks and JDBC mapping
    public Patient() {
    }
    
    /**
     * Constructor with required fields.
     * 
     * @param socialSecurityNumber the SSN (15 digits)
     * @param lastName patient's last name
     * @param firstName patient's first name
     * @param birthDate patient's birth date
     */
    public Patient(String socialSecurityNumber, String lastName, String firstName, LocalDate birthDate) {
        this.socialSecurityNumber = socialSecurityNumber;
        this.lastName = lastName;
        this.firstName = firstName;
        this.birthDate = birthDate;
    }
    
    /**
     * Full constructor with all fields.
     */
    public Patient(String socialSecurityNumber, String lastName, String firstName, 
                   LocalDate birthDate, String phone, String email, String address) {
        this.socialSecurityNumber = socialSecurityNumber;
        this.lastName = lastName;
        this.firstName = firstName;
        this.birthDate = birthDate;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }
    
    // Getters and Setters
    
    public String getSocialSecurityNumber() {
        return socialSecurityNumber;
    }
    
    public void setSocialSecurityNumber(String socialSecurityNumber) {
        this.socialSecurityNumber = socialSecurityNumber;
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
    
    public LocalDate getBirthDate() {
        return birthDate;
    }
    
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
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
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    /**
     * Calculates the patient's age based on birth date.
     * 
     * @return age in years
     */
    public int getAge() {
        if (birthDate == null) {
            return 0;
        }
        return Period.between(birthDate, LocalDate.now()).getYears();
    }
    
    /**
     * Returns the patient's full name (first + last name).
     * 
     * @return full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    /**
     * Gets the prescription history for this patient.
     * Note: This method should be implemented with a service call.
     * 
     * @return list of prescriptions (currently returns null - TODO)
     */
    public List<Prescription> getPrescriptionHistory() {
        // TODO: Implement with PrescriptionService
        return null;
    }
    
    @Override
    public String toString() {
        return "Patient{" +
                "socialSecurityNumber='" + socialSecurityNumber + '\'' +
                ", lastName='" + lastName + '\'' +
                ", firstName='" + firstName + '\'' +
                ", birthDate=" + birthDate +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", address='" + address + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Patient patient = (Patient) obj;
        return socialSecurityNumber != null && 
               socialSecurityNumber.equals(patient.socialSecurityNumber);
    }
    
    @Override
    public int hashCode() {
        return socialSecurityNumber != null ? socialSecurityNumber.hashCode() : 0;
    }
}
