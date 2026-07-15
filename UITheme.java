package com.expense.ui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * UITheme defines the entire visual identity of the application.
 * All colors, fonts, spacing, and utility methods are centralized here.
 * Used by all UI classes to maintain a consistent dark-purple aesthetic.
 */
public class UITheme {

    // =============================================
    //  COLOR PALETTE  (Dark Purple / Space Theme)
    // =============================================

    public static final Color BG_DARK       = new Color(10, 10, 25);        // Deepest background
    public static final Color BG_MEDIUM     = new Color(16, 16, 38);        // Main panel bg
    public static final Color BG_LIGHT      = new Color(22, 22, 52);        // Hover/elevated
    public static final Color SIDEBAR_BG    = new Color(12, 12, 30);        // Left sidebar
    public static final Color CARD_BG       = new Color(24, 24, 56);        // Card surfaces
    public static final Color CARD_BORDER   = new Color(50, 48, 90);        // Card borders

    public static final Color ACCENT        = new Color(124, 92, 232);      // Purple (#7c5ce8)
    public static final Color ACCENT_HOVER  = new Color(100, 70, 200);      // Purple darker
    public static final Color ACCENT_BLUE   = new Color(59, 130, 246);      // Blue (#3b82f6)
    public static final Color ACCENT_GREEN  = new Color(52, 211, 153);      // Mint green
    public static final Color ACCENT_RED    = new Color(248, 81, 73);       // Soft red
    public static final Color ACCENT_AMBER  = new Color(251, 191, 36);      // Amber/gold

    public static final Color TEXT_PRIMARY   = new Color(240, 244, 255);    // Near-white
    public static final Color TEXT_SECONDARY = new Color(160, 165, 195);    // Muted blue-grey
    public static final Color TEXT_MUTED     = new Color(90, 95, 130);      // Faint text

    public static final Color INPUT_BG      = new Color(18, 18, 44);        // Input field background
    public static final Color INPUT_BORDER  = new Color(60, 58, 100);       // Input border

    // =============================================
    //  CATEGORY COLORS
    // =============================================
    public static final Color CAT_FOOD      = new Color(255, 107, 107);    // Coral red
    public static final Color CAT_TRAVEL    = new Color(67, 211, 198);     // Teal
    public static final Color CAT_SHOPPING  = new Color(255, 167, 38);     // Orange
    public static final Color CAT_BILLS     = new Color(99, 179, 237);     // Sky blue
    public static final Color CAT_OTHERS    = new Color(183, 148, 244);    // Lavender

    // =============================================
    //  FONTS
    // =============================================
    public static Font FONT_TITLE;
    public static Font FONT_HEADING;
    public static Font FONT_SUBHEADING;
    public static Font FONT_BODY;
    public static Font FONT_SMALL;
    public static Font FONT_MONO;
    public static Font FONT_BOLD;

    // =============================================
    //  DIMENSIONS
    // =============================================
    public static final int SIDEBAR_WIDTH   = 240;
    public static final int RADIUS          = 14;    // Standard corner radius
    public static final int RADIUS_SM       = 8;
    public static final int PADDING         = 20;
    public static final int PADDING_SM      = 12;

    static {
        try {
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            // Try Segoe UI (Windows), then fall back to system SansSerif
            String fontName = "Segoe UI";
            boolean hasSegoe = false;
            for (String f : ge.getAvailableFontFamilyNames()) {
                if (f.equals("Segoe UI")) { hasSegoe = true; break; }
            }
            if (!hasSegoe) fontName = "SansSerif";

            FONT_TITLE      = new Font(fontName, Font.BOLD,  26);
            FONT_HEADING    = new Font(fontName, Font.BOLD,  18);
            FONT_SUBHEADING = new Font(fontName, Font.BOLD,  15);
            FONT_BODY       = new Font(fontName, Font.PLAIN, 14);
            FONT_SMALL      = new Font(fontName, Font.PLAIN, 12);
            FONT_MONO       = new Font("Consolas", Font.PLAIN, 13);
            FONT_BOLD       = new Font(fontName, Font.BOLD,  14);
        } catch (Exception e) {
            FONT_TITLE      = new Font("SansSerif", Font.BOLD,  26);
            FONT_HEADING    = new Font("SansSerif", Font.BOLD,  18);
            FONT_SUBHEADING = new Font("SansSerif", Font.BOLD,  15);
            FONT_BODY       = new Font("SansSerif", Font.PLAIN, 14);
            FONT_SMALL      = new Font("SansSerif", Font.PLAIN, 12);
            FONT_MONO       = new Font("Monospaced", Font.PLAIN, 13);
            FONT_BOLD       = new Font("SansSerif", Font.BOLD,  14);
        }
    }

    // =============================================
    //  UTILITY METHODS
    // =============================================

    /** Returns the display color for a given expense category. */
    public static Color categoryColor(String cat) {
        if (cat == null) return CAT_OTHERS;
        switch (cat) {
            case "Food":     return CAT_FOOD;
            case "Travel":   return CAT_TRAVEL;
            case "Shopping": return CAT_SHOPPING;
            case "Bills":    return CAT_BILLS;
            default:         return CAT_OTHERS;
        }
    }

    /** Returns a Unicode emoji icon for a category. */
    public static String categoryIcon(String cat) {
        if (cat == null) return "📦";
        switch (cat) {
            case "Food":     return "🍕";
            case "Travel":   return "✈";
            case "Shopping": return "🛒";
            case "Bills":    return "💡";
            default:         return "📦";
        }
    }

    /**
     * Configures global Swing UIManager defaults for the dark theme.
     * Call this once at app startup before any windows are shown.
     */
    public static void apply() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background",              BG_DARK);
        UIManager.put("Label.foreground",              TEXT_PRIMARY);
        UIManager.put("Button.background",             ACCENT);
        UIManager.put("Button.foreground",             Color.WHITE);
        UIManager.put("Button.font",                   FONT_BODY);
        UIManager.put("TextField.background",          INPUT_BG);
        UIManager.put("TextField.foreground",          TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground",     TEXT_PRIMARY);
        UIManager.put("TextField.border",              BorderFactory.createEmptyBorder(8,12,8,12));
        UIManager.put("PasswordField.background",      INPUT_BG);
        UIManager.put("PasswordField.foreground",      TEXT_PRIMARY);
        UIManager.put("PasswordField.caretForeground", TEXT_PRIMARY);
        UIManager.put("ComboBox.background",           INPUT_BG);
        UIManager.put("ComboBox.foreground",           TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground",  ACCENT);
        UIManager.put("ComboBox.selectionForeground",  Color.WHITE);
        UIManager.put("Table.background",              CARD_BG);
        UIManager.put("Table.foreground",              TEXT_PRIMARY);
        UIManager.put("Table.selectionBackground",     ACCENT);
        UIManager.put("Table.selectionForeground",     Color.WHITE);
        UIManager.put("Table.gridColor",               BG_LIGHT);
        UIManager.put("TableHeader.background",        BG_MEDIUM);
        UIManager.put("TableHeader.foreground",        TEXT_SECONDARY);
        UIManager.put("TableHeader.font",              FONT_BOLD);
        UIManager.put("ScrollPane.background",         BG_DARK);
        UIManager.put("ScrollBar.background",          BG_MEDIUM);
        UIManager.put("ScrollBar.thumb",               CARD_BORDER);
        UIManager.put("ScrollBar.width",               8);
        UIManager.put("OptionPane.background",         CARD_BG);
        UIManager.put("OptionPane.messageForeground",  TEXT_PRIMARY);
        UIManager.put("TextArea.background",           INPUT_BG);
        UIManager.put("TextArea.foreground",           TEXT_PRIMARY);
        UIManager.put("TextArea.caretForeground",      TEXT_PRIMARY);
        UIManager.put("Viewport.background",           BG_DARK);
        UIManager.put("ToolTip.background",            CARD_BG);
        UIManager.put("ToolTip.foreground",            TEXT_PRIMARY);
        UIManager.put("ToolTip.border",                BorderFactory.createLineBorder(CARD_BORDER));
    }

    /** Creates an empty border (padding helper). */
    public static Border padding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    /** Creates a colored rounded-line border with EmptyBorder compound. */
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER, 1, true),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );
    }
}
