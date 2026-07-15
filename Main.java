package com.expense.main;

import com.expense.db.DatabaseManager;
import com.expense.ui.LoginScreen;
import com.expense.ui.UITheme;

import javax.swing.*;

/**
 * Main entry point for the Smart Expense Tracker application.
 * Initialises the theme, database, and launches the Login screen.
 */
public class Main {

    public static void main(String[] args) {

        // Apply dark theme to all Swing components before any window is shown
        UITheme.apply();

        // Bootstrap the database (creates tables if they don't exist)
        SwingWorker<Void, Void> dbInit = new SwingWorker<>() {
            @Override protected Void doInBackground() {
                DatabaseManager.getInstance();  // triggers connection + table creation
                return null;
            }
        };
        dbInit.execute();

        // Run the UI on the Event Dispatch Thread (Swing thread-safety)
        SwingUtilities.invokeLater(() -> {
            LoginScreen login = new LoginScreen();
            login.setVisible(true);
        });
    }
}
