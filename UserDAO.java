package com.expense.dao;

import com.expense.db.DatabaseManager;
import com.expense.model.User;

import java.sql.*;

/**
 * Data Access Object for User-related database operations.
 * Handles CRUD operations for the "users" table.
 */
public class UserDAO {

    private Connection conn;

    public UserDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Inserts a new user record into the database.
     * @param user User object with name, email, hashed password
     * @return true if insertion succeeded, false otherwise
     */
    public boolean createUser(User user) {
        String sql = "INSERT INTO users (name, email, password, monthly_budget) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setDouble(4, user.getMonthlyBudget());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            // Duplicate email will throw SQLITE_CONSTRAINT
            System.err.println("[UserDAO] createUser error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Looks up a user by their email address.
     * @param email The email to search for
     * @return The matching User object, or null if not found
     */
    public User findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] findByEmail error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves a user by their primary key (id).
     */
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] findById error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Updates the monthly budget for a user.
     * @param userId ID of the user
     * @param budget New budget amount
     * @return true if update succeeded
     */
    public boolean updateBudget(int userId, double budget) {
        String sql = "UPDATE users SET monthly_budget = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, budget);
            ps.setInt(2, userId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[UserDAO] updateBudget error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks whether an email is already registered.
     */
    public boolean emailExists(String email) {
        return findByEmail(email) != null;
    }

    /**
     * Maps a ResultSet row to a User object.
     */
    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setMonthlyBudget(rs.getDouble("monthly_budget"));
        user.setCreatedAt(rs.getString("created_at"));
        return user;
    }
}
