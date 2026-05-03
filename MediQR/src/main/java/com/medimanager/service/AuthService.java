package com.medimanager.service;

import com.medimanager.model.User;
import com.medimanager.repository.AuthRepository;
import com.medimanager.util.PasswordHasher;

import java.sql.SQLException;

/**
 * Service responsible for authenticating users.
 * <p>
 * Validates credentials against the database and manages the lifecycle
 * of the user session through {@link SessionManager}.
 *
 * @author Adem
 * @version 1.0
 */
public class AuthService {

    private final AuthRepository authRepository;
    private final AuditService auditService;

    /**
     * Default constructor.
     */
    public AuthService() {
        this(new AuthRepository(), new AuditService());
    }

    AuthService(AuthRepository authRepository) {
        this(authRepository, new AuditService());
    }

    /**
     * Constructor with dependency injection, used for testing.
     *
     * @param authRepository the authentication repository
     */
    AuthService(AuthRepository authRepository, AuditService auditService) {
        this.authRepository = authRepository;
        this.auditService = auditService;
    }

    /**
     * Authenticates a user with their email and password.
     * <p>
     * On success, the user is stored in the {@link SessionManager}.
     *
     * @param email    the email address
     * @param password the plain-text password
     * @return the authenticated {@link User} if credentials are valid
     * @throws AuthenticationException if authentication fails for any reason
     */
    public User login(String email, String password) {
        if (email == null || email.isBlank()) {
            throw new AuthenticationException("Email is required");
        }
        if (password == null || password.isBlank()) {
            throw new AuthenticationException("Password is required");
        }

        try {
            AuthRepository.AuthResult result = authRepository.findByEmail(email);

            if (result == null || result.getUser() == null) {
                throw new AuthenticationException("Invalid email or password");
            }

            if (result.isInactive()) {
                throw new AuthenticationException("Account is inactive");
            }

            boolean valid = PasswordHasher.verify(password, result.getPasswordHash());
            if (!valid) {
                throw new AuthenticationException("Invalid email or password");
            }

            SessionManager.getInstance().setCurrentUser(result.getUser());
            auditService.logLogin(result.getUser().getId(), result.getUser().getRole().name());
            return result.getUser();

        } catch (IllegalArgumentException e) {
            throw new AuthenticationException(
                    "Stored password hash is invalid. Reset the local database file data/mediqr.db and retry.",
                    e
            );
        } catch (SQLException e) {
            throw new AuthenticationException("Database error during authentication", e);
        }
    }

    /**
     * Logs out the currently authenticated user.
     */
    public void logout() {
        SessionManager.getInstance().getCurrentUser()
                .ifPresent(user -> auditService.logLogout(user.getId(), user.getRole().name()));
        SessionManager.getInstance().clear();
    }

    /**
     * Exception thrown when authentication fails.
     */
    public static class AuthenticationException extends RuntimeException {
        public AuthenticationException(String message) {
            super(message);
        }

        public AuthenticationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
