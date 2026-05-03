package com.medimanager.service;

import com.medimanager.model.User;
import com.medimanager.model.UserRole;
import com.medimanager.repository.AuthRepository;
import com.medimanager.util.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link AuthService}.
 */
class AuthServiceTest {

    private AuthService authService;
    private SessionManager sessionManager;

    @BeforeEach
    void setUp() {
        sessionManager = SessionManager.getInstance();
        sessionManager.clear();
    }

    @Test
    void login_withValidCredentials_setsUserInSession() throws SQLException {
        String plainPassword = "password123";
        String hashedPassword = PasswordHasher.hash(plainPassword);
        User expectedUser = new User("12345678901", "doctor@test.com", "Dr. Test", UserRole.DOCTOR);

        AuthRepository mockRepo = createMockRepository(expectedUser, hashedPassword, false);
        authService = new AuthService(mockRepo);

        User result = authService.login("doctor@test.com", plainPassword);

        assertNotNull(result);
        assertEquals("12345678901", result.getId());
        assertEquals(UserRole.DOCTOR, result.getRole());
        assertTrue(sessionManager.isLoggedIn());
        assertEquals("12345678901", sessionManager.getCurrentUserId());
    }

    @Test
    void login_withWrongPasswordThrows() throws SQLException {
        String hashedPassword = PasswordHasher.hash("correctPassword");
        User expectedUser = new User("12345678901", "doc@test.com", "Dr. Test", UserRole.DOCTOR);

        AuthRepository mockRepo = createMockRepository(expectedUser, hashedPassword, false);
        authService = new AuthService(mockRepo);

        assertThrows(AuthService.AuthenticationException.class,
                () -> authService.login("doc@test.com", "wrongPassword"));
        assertFalse(sessionManager.isLoggedIn());
    }

    @Test
    void login_withUnknownEmailThrows() throws SQLException {
        AuthRepository mockRepo = new AuthRepository() {
            @Override
            public AuthResult findByEmail(String email) {
                return null;
            }
        };
        authService = new AuthService(mockRepo);

        assertThrows(AuthService.AuthenticationException.class,
                () -> authService.login("unknown@test.com", "password123"));
        assertFalse(sessionManager.isLoggedIn());
    }

    @Test
    void login_withInactiveAccountThrows() throws SQLException {
        User expectedUser = new User("12345678901", "inactive@test.com", "Dr. Inactive", UserRole.DOCTOR);

        AuthRepository mockRepo = createMockRepository(expectedUser, "anyHash", true);
        authService = new AuthService(mockRepo);

        AuthService.AuthenticationException ex = assertThrows(AuthService.AuthenticationException.class,
                () -> authService.login("inactive@test.com", "password123"));
        assertTrue(ex.getMessage().contains("inactive"));
        assertFalse(sessionManager.isLoggedIn());
    }

    @Test
    void login_withBlankEmailThrows() {
        authService = new AuthService(new AuthRepository() {
            @Override
            public AuthResult findByEmail(String email) {
                return null;
            }
        });

        assertThrows(AuthService.AuthenticationException.class, () -> authService.login("", "password"));
        assertThrows(AuthService.AuthenticationException.class, () -> authService.login(null, "password"));
    }

    @Test
    void login_withBlankPasswordThrows() {
        authService = new AuthService(new AuthRepository() {
            @Override
            public AuthResult findByEmail(String email) {
                return null;
            }
        });

        assertThrows(AuthService.AuthenticationException.class, () -> authService.login("test@test.com", ""));
        assertThrows(AuthService.AuthenticationException.class, () -> authService.login("test@test.com", null));
    }

    @Test
    void logout_clearsSession() throws SQLException {
        String hashedPassword = PasswordHasher.hash("password123");
        User expectedUser = new User("98765432101", "pharma@test.com", "Pharma Test", UserRole.PHARMACIST);

        AuthRepository mockRepo = createMockRepository(expectedUser, hashedPassword, false);
        authService = new AuthService(mockRepo);

        authService.login("pharma@test.com", "password123");
        assertTrue(sessionManager.isLoggedIn());

        authService.logout();
        assertFalse(sessionManager.isLoggedIn());
    }

    @Test
    void login_withInvalidStoredHash_throwsHelpfulMessage() {
        User expectedUser = new User("12345678901", "doctor@test.com", "Dr. Test", UserRole.DOCTOR);

        AuthRepository mockRepo = createMockRepository(expectedUser, "legacy-bcrypt-format", false);
        authService = new AuthService(mockRepo);

        AuthService.AuthenticationException exception = assertThrows(
                AuthService.AuthenticationException.class,
                () -> authService.login("doctor@test.com", "password123")
        );

        assertTrue(exception.getMessage().contains("Reset the local database file"));
    }

    private AuthRepository createMockRepository(User user, String passwordHash, boolean inactive) {
        return new AuthRepository() {
            @Override
            public AuthResult findByEmail(String email) {
                return new AuthResult(user, passwordHash, inactive);
            }
        };
    }
}
