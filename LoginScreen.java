package com.expense.ui;

import com.expense.service.AuthService;
import com.expense.ui.components.RoundedButton;
import com.expense.ui.components.RoundedPanel;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * LoginScreen is the first screen the user sees.
 * Features a full-window gradient background with a centered glass card.
 * Validates input and shows error messages inline.
 */
public class LoginScreen extends JFrame {

    private JTextField     emailField;
    private JPasswordField passwordField;
    private JLabel         errorLabel;
    private AuthService    authService;

    public LoginScreen() {
        authService = new AuthService();
        initUI();
    }

    private void initUI() {
        setTitle("Smart Expense Tracker – Login");
        setSize(900, 600);
        setMinimumSize(new Dimension(800, 540));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setUndecorated(false);

        // Main split panel: left branding + right form
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Deep purple gradient
                GradientPaint gp = new GradientPaint(0, 0, UITheme.BG_DARK, getWidth(), getHeight(),
                        new Color(20, 12, 48));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setOpaque(false);
        setContentPane(root);

        // ---- LEFT BRANDING PANEL ----
        JPanel left = buildBrandingPanel();
        root.add(left, BorderLayout.CENTER);

        // ---- RIGHT FORM PANEL ----
        JPanel right = buildFormPanel();
        root.add(right, BorderLayout.EAST);
    }

    /** Left half: App name, tagline, decorative circles */
    private JPanel buildBrandingPanel() {
        JPanel panel = new JPanel(null) {  // null layout for absolute positioning of decor
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Decorative glowing circles
                drawGlowCircle(g2, 80,  80,  220, new Color(124, 92, 232, 35));
                drawGlowCircle(g2, 300, 420, 160, new Color(59, 130, 246, 25));
                drawGlowCircle(g2, 60,  350,  90, new Color(52, 211, 153, 20));
            }
            private void drawGlowCircle(Graphics2D g2, int x, int y, int size, Color color) {
                g2.setColor(color);
                g2.fillOval(x - size/2, y - size/2, size, size);
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(450, 600));
        panel.setLayout(new GridBagLayout());

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        // Logo / icon
        JLabel logo = new JLabel("💰");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Smart Expense");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tracker = new JLabel("Tracker");
        tracker.setFont(new Font("Segoe UI", Font.BOLD, 38));
        tracker.setForeground(UITheme.ACCENT);
        tracker.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("<html><center>Track smarter. Spend wiser.<br>Your finances, visualized.</center></html>");
        tagline.setFont(UITheme.FONT_BODY);
        tagline.setForeground(UITheme.TEXT_SECONDARY);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        tagline.setHorizontalAlignment(SwingConstants.CENTER);

        content.add(logo);
        content.add(Box.createVerticalStrut(12));
        content.add(title);
        content.add(tracker);
        content.add(Box.createVerticalStrut(16));
        content.add(tagline);

        // Feature bullets
        String[] features = {"📊  Visual analytics & charts",
                              "🔒  Secure authentication",
                              "📁  CSV export",
                              "💡  Smart spending insights"};
        content.add(Box.createVerticalStrut(32));
        for (String f : features) {
            JLabel lbl = new JLabel(f);
            lbl.setFont(UITheme.FONT_BODY);
            lbl.setForeground(UITheme.TEXT_SECONDARY);
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            lbl.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            content.add(lbl);
        }

        panel.add(content);
        return panel;
    }

    /** Right half: the actual login form card */
    private JPanel buildFormPanel() {
        // Outer wrapper for centering
        JPanel wrapper = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                // Slightly lighter side
                g2.setColor(new Color(16, 14, 40));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        wrapper.setPreferredSize(new Dimension(420, 600));
        wrapper.setBorder(BorderFactory.createEmptyBorder(40, 30, 40, 40));

        // Form card
        JPanel card = new JPanel();
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(340, 450));

        // Heading
        JLabel heading = new JLabel("Welcome back 👋");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.TEXT_PRIMARY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Sign in to your account");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Error label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(UITheme.FONT_SMALL);
        errorLabel.setForeground(UITheme.ACCENT_RED);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Email field
        JLabel emailLbl = fieldLabel("Email address");
        emailField = styledTextField("you@example.com");

        // Password field
        JLabel passLbl = fieldLabel("Password");
        passwordField = styledPasswordField();

        // Login button
        RoundedButton loginBtn = new RoundedButton("Sign In");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.addActionListener(e -> handleLogin());

        // Enter key triggers login
        emailField.addActionListener(e -> handleLogin());
        passwordField.addActionListener(e -> handleLogin());

        // Signup link
        JPanel signupRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        signupRow.setOpaque(false);
        signupRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel noAcc = new JLabel("Don't have an account? ");
        noAcc.setFont(UITheme.FONT_SMALL);
        noAcc.setForeground(UITheme.TEXT_SECONDARY);
        JLabel signupLink = new JLabel("Sign up");
        signupLink.setFont(UITheme.FONT_SMALL);
        signupLink.setForeground(UITheme.ACCENT);
        signupLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        signupLink.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { openSignup(); }
        });
        signupRow.add(noAcc);
        signupRow.add(signupLink);

        // Assemble card
        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(20));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(emailLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(emailField);
        card.add(Box.createVerticalStrut(16));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(24));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(16));
        card.add(signupRow);

        wrapper.add(card);
        return wrapper;
    }

    // ---- Event handlers ----

    private void handleLogin() {
        String email = emailField.getText().trim();
        String pass  = new String(passwordField.getPassword());

        errorLabel.setText("Authenticating...");
        errorLabel.setForeground(UITheme.TEXT_SECONDARY);

        // Run in background to avoid freezing UI
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override protected String doInBackground() {
                return new AuthService().login(email, pass);
            }
            @Override protected void done() {
                try {
                    String result = get();
                    if ("SUCCESS".equals(result)) {
                        dispose();
                        new MainWindow().setVisible(true);
                    } else {
                        errorLabel.setForeground(UITheme.ACCENT_RED);
                        errorLabel.setText(result);
                        passwordField.setText("");
                    }
                } catch (Exception ex) {
                    errorLabel.setText("An error occurred. Try again.");
                }
            }
        };
        worker.execute();
    }

    private void openSignup() {
        dispose();
        new SignupScreen().setVisible(true);
    }

    // ---- Component helpers ----

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField styledTextField(String placeholder) {
        JTextField f = new JTextField();
        styleInput(f);
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        // Placeholder
        f.setForeground(UITheme.TEXT_MUTED);
        f.setText(placeholder);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (f.getText().equals(placeholder)) {
                    f.setText("");
                    f.setForeground(UITheme.TEXT_PRIMARY);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) {
                    f.setForeground(UITheme.TEXT_MUTED);
                    f.setText(placeholder);
                }
            }
        });
        return f;
    }

    private JPasswordField styledPasswordField() {
        JPasswordField f = new JPasswordField();
        styleInput(f);
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return f;
    }

    private void styleInput(JTextField f) {
        f.setBackground(UITheme.INPUT_BG);
        f.setForeground(UITheme.TEXT_PRIMARY);
        f.setCaretColor(UITheme.TEXT_PRIMARY);
        f.setFont(UITheme.FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.INPUT_BORDER, 1, true),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
    }
}
