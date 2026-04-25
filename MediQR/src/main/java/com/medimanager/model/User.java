package com.medimanager.model;

/**
 * Represents an authenticated user in the MediQR system.
 * <p>
 * This is a unified view of a user regardless of their underlying entity
 * (doctor, pharmacist, patient or admin). It is used by the authentication
 * layer and the session manager.
 *
 * @author Adem
 * @version 1.0
 */
public class User {

    private String id;
    private String email;
    private String fullName;
    private UserRole role;

    /**
     * Default constructor.
     */
    public User() {
    }

    /**
     * Constructs a User with all fields.
     *
     * @param id       the unique identifier (RPPS for doctor/pharmacist, SSN for patient)
     * @param email    the email address used for login
     * @param fullName the display name of the user
     * @param role     the role of the user
     */
    public User(String id, String email, String fullName, UserRole role) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    /**
     * Returns true if this user has the given role.
     *
     * @param role the role to check
     * @return true if the user has the role
     */
    public boolean hasRole(UserRole role) {
        return this.role == role;
    }

    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role=" + role +
                '}';
    }
}
