package com.medimanager.repository;

import com.medimanager.model.User;
import com.medimanager.model.UserRole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Repository for authentication-related queries.
 * <p>
 * Searches across doctor, pharmacist and patient tables to find a user
 * by their email address and retrieve their credentials.
 *
 * @author Adem
 * @version 1.0
 */
public class AuthRepository {

    private final Connection connection;

    public AuthRepository() {
        try {
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Cannot initialize AuthRepository", e);
        }
    }

    /**
     * Looks up a user by email across all user tables.
     * <p>
     * Currently searches {@code doctor} and {@code pharmacist} tables.
     * Patient login is reserved for future implementation.
     *
     * @param email the email address to look up
     * @return an {@link AuthResult} containing the user and password hash,
     *         or {@code null} if no user is found
     * @throws SQLException if a database error occurs
     */
    public AuthResult findByEmail(String email) throws SQLException {
        if (email == null || email.isBlank()) {
            return null;
        }

        String normalizedEmail = email.trim().toLowerCase();

        AuthResult result = findInDoctorTable(normalizedEmail);
        if (result != null) {
            return result;
        }

        result = findInPharmacistTable(normalizedEmail);
        if (result != null) {
            return result;
        }

        return null;
    }

    private AuthResult findInDoctorTable(String email) throws SQLException {
        String sql = "SELECT rpps, email, first_name, last_name, password_hash, active FROM doctor WHERE LOWER(email) = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    boolean active = rs.getInt("active") == 1;
                    if (!active) {
                        return new AuthResult(null, null, true);
                    }

                    User user = new User();
                    user.setId(rs.getString("rpps"));
                    user.setEmail(rs.getString("email"));
                    user.setFullName(rs.getString("first_name") + " " + rs.getString("last_name"));
                    user.setRole(UserRole.DOCTOR);

                    return new AuthResult(user, rs.getString("password_hash"), false);
                }
            }
        }
        return null;
    }

    private AuthResult findInPharmacistTable(String email) throws SQLException {
        String sql = "SELECT rpps, email, first_name, last_name, password_hash FROM pharmacist WHERE LOWER(email) = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getString("rpps"));
                    user.setEmail(rs.getString("email"));
                    user.setFullName(rs.getString("first_name") + " " + rs.getString("last_name"));
                    user.setRole(UserRole.PHARMACIST);

                    return new AuthResult(user, rs.getString("password_hash"), false);
                }
            }
        }
        return null;
    }

    /**
     * Holds the result of an authentication lookup.
     */
    public static class AuthResult {
        private final User user;
        private final String passwordHash;
        private final boolean inactive;

        public AuthResult(User user, String passwordHash, boolean inactive) {
            this.user = user;
            this.passwordHash = passwordHash;
            this.inactive = inactive;
        }

        public User getUser() {
            return user;
        }

        public String getPasswordHash() {
            return passwordHash;
        }

        public boolean isInactive() {
            return inactive;
        }
    }
}
