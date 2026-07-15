package com.expense.service;

import com.expense.dao.ExpenseDAO;
import com.expense.model.Expense;
import com.expense.model.User;
import com.expense.util.SessionManager;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * ExpenseService provides the business logic layer for expense management.
 * Delegates to ExpenseDAO for actual database operations.
 */
public class ExpenseService {

    private ExpenseDAO expenseDAO;

    public ExpenseService() {
        this.expenseDAO = new ExpenseDAO();
    }

    /** Returns current user ID from session. */
    private int userId() {
        return SessionManager.getInstance().getCurrentUser().getId();
    }

    /** Returns current month in YYYY-MM format. */
    public static String currentMonth() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
    }

    // ---- CRUD ----

    /**
     * Validates and adds a new expense.
     * @return "SUCCESS" or error message
     */
    public String addExpense(String amountStr, String category, String date, String note) {
        String err = validate(amountStr, category, date);
        if (err != null) return err;

        double amount = Double.parseDouble(amountStr.trim());
        Expense expense = new Expense(userId(), amount, category, date.trim(), note.trim());
        return expenseDAO.addExpense(expense) ? "SUCCESS" : "Failed to add expense.";
    }

    /**
     * Validates and updates an existing expense.
     * @return "SUCCESS" or error message
     */
    public String updateExpense(int id, String amountStr, String category, String date, String note) {
        String err = validate(amountStr, category, date);
        if (err != null) return err;

        double amount = Double.parseDouble(amountStr.trim());
        Expense expense = new Expense(userId(), amount, category, date.trim(), note == null ? "" : note.trim());
        expense.setId(id);
        return expenseDAO.updateExpense(expense) ? "SUCCESS" : "Failed to update expense.";
    }

    /** Deletes an expense by ID. */
    public boolean deleteExpense(int expenseId) {
        return expenseDAO.deleteExpense(expenseId, userId());
    }

    // ---- Queries ----

    /** Gets all expenses for the current user. */
    public List<Expense> getAllExpenses() {
        return expenseDAO.getAll(userId());
    }

    /** Gets expenses filtered by category. */
    public List<Expense> getByCategory(String category) {
        return expenseDAO.getByCategory(userId(), category);
    }

    /** Gets expenses within a date range (YYYY-MM-DD format). */
    public List<Expense> getByDateRange(String from, String to) {
        return expenseDAO.getByDateRange(userId(), from, to);
    }

    /** Gets expenses for a specific month (YYYY-MM). */
    public List<Expense> getByMonth(String yearMonth) {
        return expenseDAO.getByMonth(userId(), yearMonth);
    }

    /** Gets this month's expenses. */
    public List<Expense> getThisMonthExpenses() {
        return getByMonth(currentMonth());
    }

    /** Gets the last N expenses. */
    public List<Expense> getRecent(int n) {
        return expenseDAO.getRecent(userId(), n);
    }

    // ---- Analytics ----

    /** Total amount spent this month. */
    public double getThisMonthTotal() {
        return expenseDAO.getTotalThisMonth(userId(), currentMonth());
    }

    /** Total amount spent ever. */
    public double getTotalAmount() {
        return expenseDAO.getTotalAmount(userId());
    }

    /** Total number of expense records. */
    public int getTotalCount() {
        return expenseDAO.getTotalCount(userId());
    }

    /** Category totals for the given month (used by pie chart). */
    public Map<String, Double> getCategoryTotals(String yearMonth) {
        return expenseDAO.getCategoryTotals(userId(), yearMonth);
    }

    /** Monthly totals for last N months (used by bar chart). */
    public Map<String, Double> getMonthlyTotals(int months) {
        return expenseDAO.getMonthlyTotals(userId(), months);
    }

    /**
     * Returns a smart suggestion string based on spending patterns.
     * Shown on the dashboard to help users track habits.
     */
    public String getSmartSuggestion() {
        Map<String, Double> cats = getCategoryTotals(currentMonth());
        if (cats.isEmpty()) return "Start adding expenses to see insights!";

        // Find top category
        String topCat = cats.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        if (topCat == null) return "";

        double topAmount = cats.get(topCat);
        double total = getThisMonthTotal();
        double pct = total > 0 ? (topAmount / total) * 100 : 0;

        User u = SessionManager.getInstance().getCurrentUser();
        double budget = u != null ? u.getMonthlyBudget() : 0;

        if (budget > 0 && total > budget) {
            return String.format("⚠ Budget exceeded! Spent ₹%.0f of ₹%.0f budget this month.", total, budget);
        }

        return String.format("💡 You spent the most on %s (%.0f%% of this month's total).", topCat, pct);
    }

    // ---- Validation ----
    private String validate(String amountStr, String category, String date) {
        if (amountStr == null || amountStr.trim().isEmpty())
            return "Amount is required.";
        try {
            double amt = Double.parseDouble(amountStr.trim());
            if (amt <= 0) return "Amount must be greater than 0.";
        } catch (NumberFormatException e) {
            return "Amount must be a valid number.";
        }
        if (category == null || category.trim().isEmpty())
            return "Please select a category.";
        if (date == null || date.trim().isEmpty())
            return "Date is required.";
        if (!date.trim().matches("\\d{4}-\\d{2}-\\d{2}"))
            return "Date must be in YYYY-MM-DD format.";
        return null; // no error
    }

}
