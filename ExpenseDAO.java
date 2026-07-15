package com.expense.dao;

import com.expense.db.DatabaseManager;
import com.expense.model.Expense;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for Expense-related database operations.
 * Handles all CRUD and analytical queries for the "expenses" table.
 */
public class ExpenseDAO {

    private Connection conn;

    public ExpenseDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Inserts a new expense record.
     * @param expense Expense object to persist
     * @return true if insertion succeeded
     */
    public boolean addExpense(Expense expense) {
        String sql = "INSERT INTO expenses (user_id, amount, category, date, note) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, expense.getUserId());
            ps.setDouble(2, expense.getAmount());
            ps.setString(3, expense.getCategory());
            ps.setString(4, expense.getDate());
            ps.setString(5, expense.getNote());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] addExpense error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates an existing expense record.
     * @param expense Expense object with updated fields (id must be set)
     * @return true if update succeeded
     */
    public boolean updateExpense(Expense expense) {
        String sql = "UPDATE expenses SET amount=?, category=?, date=?, note=? WHERE id=? AND user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, expense.getAmount());
            ps.setString(2, expense.getCategory());
            ps.setString(3, expense.getDate());
            ps.setString(4, expense.getNote());
            ps.setInt(5, expense.getId());
            ps.setInt(6, expense.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] updateExpense error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes an expense by its ID.
     * @param expenseId The expense's primary key
     * @param userId The owning user's ID (security check)
     * @return true if deletion succeeded
     */
    public boolean deleteExpense(int expenseId, int userId) {
        String sql = "DELETE FROM expenses WHERE id=? AND user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, expenseId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] deleteExpense error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all expenses for a user, ordered newest-first.
     */
    public List<Expense> getAll(int userId) {
        String sql = "SELECT * FROM expenses WHERE user_id=? ORDER BY date DESC, id DESC";
        return query(sql, userId);
    }

    /**
     * Retrieves expenses filtered by category.
     */
    public List<Expense> getByCategory(int userId, String category) {
        String sql = "SELECT * FROM expenses WHERE user_id=? AND category=? ORDER BY date DESC";
        List<Expense> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, category);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getByCategory error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Retrieves expenses within a date range (inclusive).
     * @param from Start date in YYYY-MM-DD format
     * @param to   End date in YYYY-MM-DD format
     */
    public List<Expense> getByDateRange(int userId, String from, String to) {
        String sql = "SELECT * FROM expenses WHERE user_id=? AND date BETWEEN ? AND ? ORDER BY date DESC";
        List<Expense> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, from);
            ps.setString(3, to);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getByDateRange error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Retrieves expenses for a specific month (e.g., "2024-03").
     */
    public List<Expense> getByMonth(int userId, String yearMonth) {
        String sql = "SELECT * FROM expenses WHERE user_id=? AND strftime('%Y-%m', date)=? ORDER BY date DESC";
        List<Expense> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, yearMonth);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getByMonth error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns the total spent this month for a user.
     */
    public double getTotalThisMonth(int userId, String yearMonth) {
        String sql = "SELECT SUM(amount) FROM expenses WHERE user_id=? AND strftime('%Y-%m', date)=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, yearMonth);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getTotalThisMonth error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Returns a map of category -> total amount for the given month.
     * Used for pie chart rendering on the dashboard.
     */
    public Map<String, Double> getCategoryTotals(int userId, String yearMonth) {
        String sql = "SELECT category, SUM(amount) as total FROM expenses " +
                     "WHERE user_id=? AND strftime('%Y-%m', date)=? GROUP BY category ORDER BY total DESC";
        Map<String, Double> map = new LinkedHashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, yearMonth);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                map.put(rs.getString("category"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getCategoryTotals error: " + e.getMessage());
        }
        return map;
    }

    /**
     * Returns monthly totals for the last N months.
     * Used for the bar chart in Reports panel.
     */
    public Map<String, Double> getMonthlyTotals(int userId, int months) {
        String sql = "SELECT strftime('%Y-%m', date) as month, SUM(amount) as total " +
                     "FROM expenses WHERE user_id=? " +
                     "GROUP BY month ORDER BY month DESC LIMIT ?";
        Map<String, Double> map = new LinkedHashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, months);
            ResultSet rs = ps.executeQuery();
            List<String> months_list = new ArrayList<>();
            List<Double> totals = new ArrayList<>();
            while (rs.next()) {
                months_list.add(0, rs.getString("month"));
                totals.add(0, rs.getDouble("total"));
            }
            for (int i = 0; i < months_list.size(); i++) {
                map.put(months_list.get(i), totals.get(i));
            }
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getMonthlyTotals error: " + e.getMessage());
        }
        return map;
    }

    /**
     * Returns the 5 most recent expenses (for dashboard preview).
     */
    public List<Expense> getRecent(int userId, int limit) {
        String sql = "SELECT * FROM expenses WHERE user_id=? ORDER BY date DESC, id DESC LIMIT ?";
        List<Expense> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getRecent error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns total count of all expenses for a user.
     */
    public int getTotalCount(int userId) {
        String sql = "SELECT COUNT(*) FROM expenses WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getTotalCount error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Returns total amount spent overall by a user.
     */
    public double getTotalAmount(int userId) {
        String sql = "SELECT SUM(amount) FROM expenses WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] getTotalAmount error: " + e.getMessage());
        }
        return 0;
    }

    // Helper: run a parameterized query returning a list of Expense objects
    private List<Expense> query(String sql, int userId) {
        List<Expense> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[ExpenseDAO] query error: " + e.getMessage());
        }
        return list;
    }

    // Maps a ResultSet row to an Expense object
    private Expense mapRow(ResultSet rs) throws SQLException {
        Expense e = new Expense();
        e.setId(rs.getInt("id"));
        e.setUserId(rs.getInt("user_id"));
        e.setAmount(rs.getDouble("amount"));
        e.setCategory(rs.getString("category"));
        e.setDate(rs.getString("date"));
        e.setNote(rs.getString("note"));
        e.setCreatedAt(rs.getString("created_at"));
        return e;
    }
}
