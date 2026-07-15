package com.expense.util;

import com.expense.model.Expense;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Utility class to export expense data as a CSV file.
 * Useful for reporting and external analysis.
 */
public class CSVExporter {

    /**
     * Exports a list of expenses to a CSV file.
     * @param expenses The list of Expense objects to export
     * @param filePath The path to the output CSV file
     * @throws IOException If file writing fails
     */
    public static void exportToCSV(List<Expense> expenses, String filePath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Write header row
            writer.println("ID,Amount (₹),Category,Date,Note");

            // Write each expense as a CSV row
            for (Expense expense : expenses) {
                String note = expense.getNote() == null ? "" : expense.getNote().replace(",", ";");
                writer.printf("%d,%.2f,%s,%s,%s%n",
                        expense.getId(),
                        expense.getAmount(),
                        expense.getCategory(),
                        expense.getDate(),
                        note);
            }

            writer.flush();
        }
    }
}
