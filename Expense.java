package com.expense.model;

/**
 * Expense model representing a single expense entry.
 * Linked to a user via userId (foreign key).
 */
public class Expense {
    private int id;
    private int userId;
    private double amount;
    private String category;
    private String date;          // Format: YYYY-MM-DD
    private String note;
    private String createdAt;

    // Supported expense categories
    public static final String[] CATEGORIES = {"Food", "Travel", "Shopping", "Bills", "Others"};

    public Expense() {}

    public Expense(int userId, double amount, String category, String date, String note) {
        this.userId = userId;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.note = note;
    }

    // --- Getters and Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Expense{id=" + id + ", amount=" + amount + ", category='" + category + "', date='" + date + "'}";
    }
}
