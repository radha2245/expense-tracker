package com.expense.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseManager handles all SQLite connection setup and table creation.
 * Uses Singleton pattern so only one connection is maintained throughout the app.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:expense_tracker.db";
    private static DatabaseManager instance;
    private Connection connection;

    // Private constructor - use getInstance()
    private DatabaseManager() {
        try {
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true);
            System.out.println("[DB] Connected to SQLite database.");
            createTables();
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] SQLite JDBC driver not found. Make sure sqlite-jdbc jar is in lib/");
            throw new RuntimeException("SQLite driver missing", e);
        } catch (SQLException e) {
            System.err.println("[DB] Failed to connect: " + e.getMessage());
            throw new RuntimeException("DB connection failed", e);
        }
    }

    /** Returns the singleton DatabaseManager instance. */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /** Returns the active SQLite connection. */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Creates required database tables if they do not already exist.
     * Tables: users, expenses
     */
    private void createTables() throws SQLException {
        Statement stmt = connection.createStatement();

        // Users table
        stmt.execute(
            "CREATE TABLE IF NOT EXISTS users (" +
            "  id            INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  name          TEXT    NOT NULL," +
            "  email         TEXT    UNIQUE NOT NULL," +
            "  password      TEXT    NOT NULL," +
            "  monthly_budget REAL   DEFAULT 0," +
            "  created_at    TEXT    DEFAULT CURRENT_TIMESTAMP" +
            ")"
        );

        // Expenses table (user_id references users.id)
        stmt.execute(
            "CREATE TABLE IF NOT EXISTS expenses (" +
            "  id         INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  user_id    INTEGER NOT NULL," +
            "  amount     REAL    NOT NULL," +
            "  category   TEXT    NOT NULL," +
            "  date       TEXT    NOT NULL," +
            "  note       TEXT," +
            "  created_at TEXT    DEFAULT CURRENT_TIMESTAMP," +
            "  FOREIGN KEY (user_id) REFERENCES users(id)" +
            ")"
        );

        stmt.close();
        System.out.println("[DB] Tables verified/created successfully.");
    }

    /** Closes the database connection (call on app exit). */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}
