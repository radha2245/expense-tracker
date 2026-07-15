package com.expense.ui.components;

import com.expense.ui.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * RoundedButton is a fully custom Swing button with:
 * - Rounded corners using Java2D clipping
 * - Gradient fill for primary style
 * - Hover and press animations using Swing Timer
 * - Supports "primary", "danger", "ghost" visual styles
 */
public class RoundedButton extends JButton {

    public enum Style { PRIMARY, DANGER, GHOST, SUCCESS }

    private Style style;
    private Color baseColor;
    private Color hoverColor;
    private Color currentColor;        // Animated current fill
    private float alpha = 1.0f;
    private int radius = 10;

    // Transition animation
    private Timer hoverTimer;
    private boolean hovering = false;
    private int animStep = 0;
    private static final int ANIM_STEPS = 8;

    public RoundedButton(String text) {
        this(text, Style.PRIMARY);
    }

    public RoundedButton(String text, Style style) {
        super(text);
        this.style = style;
        applyStyle();
        setupButton();
        setupHoverAnimation();
    }

    private void applyStyle() {
        switch (style) {
            case PRIMARY:
                baseColor  = UITheme.ACCENT;
                hoverColor = UITheme.ACCENT_HOVER;
                break;
            case DANGER:
                baseColor  = new Color(180, 50, 50);
                hoverColor = new Color(220, 60, 60);
                break;
            case SUCCESS:
                baseColor  = new Color(30, 160, 110);
                hoverColor = new Color(40, 190, 130);
                break;
            case GHOST:
                baseColor  = UITheme.CARD_BG;
                hoverColor = UITheme.BG_LIGHT;
                break;
        }
        currentColor = baseColor;
    }

    private void setupButton() {
        setFont(UITheme.FONT_BOLD);
        setForeground(UITheme.TEXT_PRIMARY);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(getPreferredSize().width, 42));
    }

    private void setupHoverAnimation() {
        hoverTimer = new Timer(16, e -> {
            if (hovering) {
                if (animStep < ANIM_STEPS) animStep++;
            } else {
                if (animStep > 0) animStep--;
            }
            float t = (float) animStep / ANIM_STEPS;
            currentColor = blend(baseColor, hoverColor, t);
            repaint();
            if ((hovering && animStep == ANIM_STEPS) || (!hovering && animStep == 0)) {
                hoverTimer.stop();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                hovering = true;
                hoverTimer.start();
            }
            @Override public void mouseExited(MouseEvent e) {
                hovering = false;
                hoverTimer.start();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        // Draw rounded fill
        g2.setColor(currentColor);
        g2.fillRoundRect(0, 0, w, h, radius * 2, radius * 2);

        // Draw border for ghost
        if (style == Style.GHOST) {
            g2.setColor(UITheme.CARD_BORDER);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, radius * 2, radius * 2);
        }

        // Draw label
        FontMetrics fm = g2.getFontMetrics(getFont());
        g2.setFont(getFont());
        g2.setColor(getForeground());
        int x = (w - fm.stringWidth(getText())) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), x, y);

        g2.dispose();
    }

    @Override
    public void setPreferredSize(Dimension d) {
        super.setPreferredSize(new Dimension(d.width, 42));
    }

    /** Blends two colors by factor t (0=c1, 1=c2). */
    private Color blend(Color c1, Color c2, float t) {
        int r = (int)(c1.getRed()   + t * (c2.getRed()   - c1.getRed()));
        int g = (int)(c1.getGreen() + t * (c2.getGreen() - c1.getGreen()));
        int b = (int)(c1.getBlue()  + t * (c2.getBlue()  - c1.getBlue()));
        return new Color(
            Math.max(0, Math.min(255, r)),
            Math.max(0, Math.min(255, g)),
            Math.max(0, Math.min(255, b))
        );
    }

    public void setRadius(int radius) { this.radius = radius; }
}
