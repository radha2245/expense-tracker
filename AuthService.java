package com.expense.service;

import com.expense.dao.UserDAO;
import com.expense.model.User;
import com.expense.util.PasswordUtil;
import com.expense.util.SessionManager;

/**
 * AuthService handles all authentication business logic:
 * registration, login, logout, and password validation.
 */
public class AuthService {

    private UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Registers a new user with validation.
     * @param name     Display name
     * @param email    Email address (must be unique)
     * @param password Plain-text password (will be hashed)
     * @return Result message: "SUCCESS" or an error description
     */
    public String register(String name, String email, String password) {
        // --- Input Validation ---
        if (name == null || name.trim().isEmpty())
            return "Name cannot be empty.";
        if (email == null || email.trim().isEmpty())
            return "Email cannot be empty.";
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"))
            return "Please enter a valid email address.";
        if (password == null || password.length() < 6)
            return "Password must be at least 6 characters.";

        // --- Duplicate check ---
        if (userDAO.emailExists(email.trim().toLowerCase())) {
            return "An account with this email already exists.";
        }

        // --- Hash password and create user ---
        String hashedPassword = PasswordUtil.hashPassword(password);
        User user = new User(name.trim(), email.trim().toLowerCase(), hashedPassword);

        boolean created = userDAO.createUser(user);
        return created ? "SUCCESS" : "Registration failed. Please try again.";
    }

    /**
     * Logs in a user with email and password.
     * On success, stores the user in the SessionManager.
     * @return Result message: "SUCCESS" or an error description
     */
    public String login(String email, String password) {
        if (email == null || email.trim().isEmpty())
            return "Email cannot be empty.";
        if (password == null || password.isEmpty())
            return "Password cannot be empty.";

        User user = userDAO.findByEmail(email.trim().toLowerCase());

        if (user == null) {
            return "No account found with this email.";
        }

        if (!PasswordUtil.checkPassword(password, user.getPassword())) {
            return "Incorrect password. Please try again.";
        }

        // Store user in session
        SessionManager.getInstance().login(user);
        return "SUCCESS";
    }

    /**
     * Logs out the current user by clearing the session.
     */
    public void logout() {
        SessionManager.getInstance().logout();
    }

    /**
     * Updates the monthly budget for the logged-in user.
     * @param budget New budget value (must be >= 0)
     * @return true if update was successful
     */
    public boolean updateBudget(double budget) {
        if (budget < 0) return false;
        User currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser == null) return false;

        boolean ok = new UserDAO().updateBudget(currentUser.getId(), budget);
        if (ok) {
            currentUser.setMonthlyBudget(budget);
            SessionManager.getInstance().updateCurrentUser(currentUser);
        }
        return ok;
    }
}
