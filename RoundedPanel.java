package com.expense.ui.components;

import com.expense.ui.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * RoundedPanel is a custom JPanel that draws:
 * - A background with a configurable color and corner radius
 * - An optional border stroke
 * - An optional gradient fill (top-to-bottom)
 *
 * All other content is painted on top by child components.
 */
public class RoundedPanel extends JPanel {

    private int radius;
    private Color bg;
    private Color borderColor;
    private boolean useGradient;
    private Color gradientEndColor;

    /** Standard card panel (dark background, no gradient). */
    public RoundedPanel() {
        this(UITheme.CARD_BG, UITheme.CARD_BORDER, UITheme.RADIUS);
    }

    /** Panel with specific background and border color. */
    public RoundedPanel(Color bg, Color border, int radius) {
        this.bg          = bg;
        this.borderColor = border;
        this.radius      = radius;
        this.useGradient = false;
        setOpaque(false);
    }

    /** Panel with vertical gradient. */
    public RoundedPanel(Color gradientStart, Color gradientEnd, Color border, int radius) {
        this.bg               = gradientStart;
        this.gradientEndColor = gradientEnd;
        this.borderColor      = border;
        this.radius           = radius;
        this.useGradient      = true;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        // Draw background (solid or gradient)
        if (useGradient && gradientEndColor != null) {
            GradientPaint gp = new GradientPaint(0, 0, bg, 0, h, gradientEndColor);
            g2.setPaint(gp);
        } else {
            g2.setColor(bg);
        }
        g2.fillRoundRect(0, 0, w, h, radius * 2, radius * 2);

        // Draw border
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, radius * 2, radius * 2);
        }

        g2.dispose();
        super.paintComponent(g);
    }

    /** Change background color dynamically. */
    public void setBgColor(Color bg) {
        this.bg = bg;
        repaint();
    }
}
