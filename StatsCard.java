package com.expense.ui.components;

import com.expense.ui.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * StatsCard displays a single KPI metric in a visually rich card.
 * Shows an icon, label, and value with a colored accent border on the left.
 *
 * Used on the Dashboard panel for: Total Spent, This Month, Budget, etc.
 */
public class StatsCard extends JPanel {

    private String icon;
    private String label;
    private String value;
    private Color accentColor;
    private String subtext;     // Optional smaller text below value

    public StatsCard(String icon, String label, String value, Color accentColor) {
        this(icon, label, value, accentColor, null);
    }

    public StatsCard(String icon, String label, String value, Color accentColor, String subtext) {
        this.icon        = icon;
        this.label       = label;
        this.value       = value;
        this.accentColor = accentColor;
        this.subtext     = subtext;
        setOpaque(false);
        setPreferredSize(new Dimension(200, 115));
    }

    /** Update the displayed value and optionally subtext without recreating the card. */
    public void updateValue(String newValue, String newSubtext) {
        this.value   = newValue;
        this.subtext = newSubtext;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        // --- Card background ---
        g2.setColor(UITheme.CARD_BG);
        g2.fillRoundRect(0, 0, w, h, UITheme.RADIUS * 2, UITheme.RADIUS * 2);

        // --- Border ---
        g2.setColor(UITheme.CARD_BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, w-1, h-1, UITheme.RADIUS * 2, UITheme.RADIUS * 2);

        // --- Accent left stripe ---
        int stripeW = 4;
        g2.setColor(accentColor);
        // Clip to card bounds first
        Shape clip = new RoundRectangle2D.Float(0, 0, w, h, UITheme.RADIUS * 2, UITheme.RADIUS * 2);
        g2.clip(clip);
        g2.fillRect(0, 0, stripeW, h);
        g2.setClip(null);

        // --- Accent circle icon bg ---
        int iconBgSize = 40;
        int iconBgX = w - iconBgSize - 14;
        int iconBgY = (h - iconBgSize) / 2;
        g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 40));
        g2.fillOval(iconBgX, iconBgY, iconBgSize, iconBgSize);

        // --- Icon ---
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        FontMetrics emFm = g2.getFontMetrics();
        int iconX = iconBgX + (iconBgSize - emFm.stringWidth(icon)) / 2;
        int iconY = iconBgY + (iconBgSize + emFm.getAscent() - emFm.getDescent()) / 2 - 2;
        g2.setColor(accentColor);
        g2.drawString(icon, iconX, iconY);

        // --- Label (top) ---
        int leftPad = stripeW + 14;
        g2.setFont(UITheme.FONT_SMALL);
        g2.setColor(UITheme.TEXT_SECONDARY);
        g2.drawString(label.toUpperCase(), leftPad, 26);

        // --- Value (big) ---
        g2.setFont(UITheme.FONT_HEADING);
        g2.setColor(UITheme.TEXT_PRIMARY);
        g2.drawString(value, leftPad, 58);

        // --- Subtext (bottom) ---
        if (subtext != null && !subtext.isEmpty()) {
            g2.setFont(UITheme.FONT_SMALL);
            g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString(subtext, leftPad, 80);
        }

        g2.dispose();
    }
}
