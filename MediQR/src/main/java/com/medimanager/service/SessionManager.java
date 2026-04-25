package com.medimanager.service;

import com.medimanager.model.User;
import com.medimanager.model.UserRole;

import java.util.Optional;

/**
 * Singleton session manager that holds the currently authenticated user.
 * <p>
 * This class is thread-safe and provides a central point of access
 * for the identity and role of the user interacting with the system.
 *
 * @author Adem
 * @version 1.0
 */
public class SessionManager {

    private static volatile SessionManager instance;
    private static final Object lock = new Object();

    private User currentUser;

    private SessionManager() {
    }

    /**
     * Returns the singleton instance of the session manager.
     *
     * @return the session manager instance
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new SessionManager();
                }
            }
        }
        return instance;
    }

    /**
     * Sets the currently authenticated user.
     *
     * @param user the authenticated user, or {@code null} to clear
     */
    public void setCurrentUser(User user) {
        synchronized (lock) {
            this.currentUser = user;
        }
    }

    /**
     * Returns the currently authenticated user, if any.
     *
     * @return an {@link Optional} containing the user, or empty if no user is logged in
     */
    public Optional<User> getCurrentUser() {
        synchronized (lock) {
            return Optional.ofNullable(currentUser);
        }
    }

    /**
     * Returns the ID of the currently authenticated user.
     *
     * @return the user id, or {@code null} if no user is logged in
     */
    public String getCurrentUserId() {
        synchronized (lock) {
            return currentUser != null ? currentUser.getId() : null;
        }
    }

    /**
     * Checks whether a user is currently logged in.
     *
     * @return {@code true} if a user is authenticated
     */
    public boolean isLoggedIn() {
        synchronized (lock) {
            return currentUser != null;
        }
    }

    /**
     * Checks whether the current user has the given role.
     *
     * @param role the role to check
     * @return {@code true} if a user is logged in and has the role
     */
    public boolean hasRole(UserRole role) {
        synchronized (lock) {
            return currentUser != null && currentUser.hasRole(role);
        }
    }

    /**
     * Clears the current session (logout).
     */
    public void clear() {
        synchronized (lock) {
            this.currentUser = null;
        }
    }
}
