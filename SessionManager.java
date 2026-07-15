package com.expense.util;

import com.expense.model.User;

/**
 * Singleton session manager to track the currently logged-in user.
 * Provides global access to the current user throughout the application.
 */
public class SessionManager {

    // The single instance (Singleton pattern)
    private static SessionManager instance;

    // The currently logged-in user (null if not logged in)
    private User currentUser;

    // Private constructor to prevent instantiation
    private SessionManager() {}

    /**
     * Gets the singleton instance of SessionManager.
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Logs in a user by storing their info in the session.
     * @param user The authenticated User object
     */
    public void login(User user) {
        this.currentUser = user;
    }

    /**
     * Logs out the current user by clearing the session.
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * Checks whether any user is currently logged in.
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Gets the currently logged-in user.
     * @return The current User, or null if not logged in
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Updates the current user's data (e.g., after editing budget).
     */
    public void updateCurrentUser(User user) {
        this.currentUser = user;
    }
}
