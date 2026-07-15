package com.expense.ui;

import com.expense.service.AuthService;
import com.expense.ui.components.RoundedButton;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * SignupScreen lets new users create an account.
 * Mirrors the LoginScreen layout with a registration form.
 */
public class SignupScreen extends JFrame {

    private JTextField     nameField;
    private JTextField     emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JLabel         errorLabel;
    private AuthService    authService;

    public SignupScreen() {
        authService = new AuthService();
        initUI();
    }

    private void initUI() {
        setTitle("Smart Expense Tracker – Sign Up");
        setSize(900, 640);
        setMinimumSize(new Dimension(800, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, UITheme.BG_DARK, getWidth(), getHeight(),
                        new Color(20, 12, 48));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        setContentPane(root);

        root.add(buildBrandingPanel(), BorderLayout.CENTER);
        root.add(buildFormPanel(),     BorderLayout.EAST);
    }

    private JPanel buildBrandingPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(124, 92, 232, 28));
                g2.fillOval(-60, -60, 300, 300);
                g2.setColor(new Color(59, 130, 246, 20));
                g2.fillOval(200, 350, 200, 200);
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(450, 640));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("📈");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Join Smart Expense");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Tracker Today");
        sub.setFont(new Font("Segoe UI", Font.BOLD, 30));
        sub.setForeground(UITheme.ACCENT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel desc = new JLabel("<html><center>Create your free account and start<br>managing your finances intelligently.</center></html>");
        desc.setFont(UITheme.FONT_BODY);
        desc.setForeground(UITheme.TEXT_SECONDARY);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);
        desc.setHorizontalAlignment(SwingConstants.CENTER);

        content.add(logo);
        content.add(Box.createVerticalStrut(12));
        content.add(title);
        content.add(sub);
        content.add(Box.createVerticalStrut(16));
        content.add(desc);

        String[] steps = {"✅  Set your monthly budget",
                          "✅  Track every rupee spent",
                          "✅  Export reports to CSV",
                          "✅  Get smart spending tips"};
        content.add(Box.createVerticalStrut(30));
        for (String s : steps) {
            JLabel lbl = new JLabel(s);
            lbl.setFont(UITheme.FONT_BODY);
            lbl.setForeground(UITheme.TEXT_SECONDARY);
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            lbl.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            content.add(lbl);
        }

        panel.add(content);
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(16, 14, 40));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        wrapper.setPreferredSize(new Dimension(420, 640));
        wrapper.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 40));

        JPanel card = new JPanel();
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Create account");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.TEXT_PRIMARY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Fill in your details below");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorLabel = new JLabel(" ");
        errorLabel.setFont(UITheme.FONT_SMALL);
        errorLabel.setForeground(UITheme.ACCENT_RED);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // --- Fields ---
        JLabel nameLbl  = fieldLabel("Full Name");
        nameField = styledField();

        JLabel emailLbl = fieldLabel("Email Address");
        emailField = styledField();

        JLabel passLbl  = fieldLabel("Password  (min 6 characters)");
        passwordField = styledPassField();

        JLabel confLbl  = fieldLabel("Confirm Password");
        confirmField  = styledPassField();

        // Signup button
        RoundedButton signupBtn = new RoundedButton("Create Account", RoundedButton.Style.SUCCESS);
        signupBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signupBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        signupBtn.addActionListener(e -> handleSignup());

        // Login link
        JPanel loginRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        loginRow.setOpaque(false);
        loginRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel already = new JLabel("Already have an account? ");
        already.setFont(UITheme.FONT_SMALL);
        already.setForeground(UITheme.TEXT_SECONDARY);
        JLabel loginLink = new JLabel("Log in");
        loginLink.setFont(UITheme.FONT_SMALL);
        loginLink.setForeground(UITheme.ACCENT);
        loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { openLogin(); }
        });
        loginRow.add(already);
        loginRow.add(loginLink);

        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(14));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(nameLbl);
        card.add(Box.createVerticalStrut(5));
        card.add(nameField);
        card.add(Box.createVerticalStrut(12));
        card.add(emailLbl);
        card.add(Box.createVerticalStrut(5));
        card.add(emailField);
        card.add(Box.createVerticalStrut(12));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(5));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(12));
        card.add(confLbl);
        card.add(Box.createVerticalStrut(5));
        card.add(confirmField);
        card.add(Box.createVerticalStrut(22));
        card.add(signupBtn);
        card.add(Box.createVerticalStrut(14));
        card.add(loginRow);

        wrapper.add(card);
        return wrapper;
    }

    private void handleSignup() {
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();
        String pass  = new String(passwordField.getPassword());
        String conf  = new String(confirmField.getPassword());

        // Client-side confirm check
        if (!pass.equals(conf)) {
            showError("Passwords do not match.");
            return;
        }

        errorLabel.setText("Creating account...");
        errorLabel.setForeground(UITheme.TEXT_SECONDARY);

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override protected String doInBackground() {
                return authService.register(name, email, pass);
            }
            @Override protected void done() {
                try {
                    String result = get();
                    if ("SUCCESS".equals(result)) {
                        JOptionPane.showMessageDialog(SignupScreen.this,
                            "Account created! Please log in.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                        openLogin();
                    } else {
                        showError(result);
                    }
                } catch (Exception ex) {
                    showError("Unexpected error. Please try again.");
                }
            }
        };
        worker.execute();
    }

    private void showError(String msg) {
        errorLabel.setForeground(UITheme.ACCENT_RED);
        errorLabel.setText(msg);
    }

    private void openLogin() {
        dispose();
        new LoginScreen().setVisible(true);
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        f.setBackground(UITheme.INPUT_BG);
        f.setForeground(UITheme.TEXT_PRIMARY);
        f.setCaretColor(UITheme.TEXT_PRIMARY);
        f.setFont(UITheme.FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.INPUT_BORDER, 1, true),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return f;
    }

    private JPasswordField styledPassField() {
        JPasswordField f = new JPasswordField();
        f.setBackground(UITheme.INPUT_BG);
        f.setForeground(UITheme.TEXT_PRIMARY);
        f.setCaretColor(UITheme.TEXT_PRIMARY);
        f.setFont(UITheme.FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.INPUT_BORDER, 1, true),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return f;
    }
}
