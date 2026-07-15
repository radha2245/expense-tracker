package com.expense.ui;

import com.expense.service.AuthService;
import com.expense.ui.components.RoundedButton;
import com.expense.ui.panels.*;
import com.expense.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * MainWindow is the primary application shell after login.
 * Uses a BorderLayout with:
 *  - West:   Animated sidebar with navigation links
 *  - Center: CardLayout content area (swaps between panels)
 */
public class MainWindow extends JFrame {

    private CardLayout   cardLayout;
    private JPanel       contentArea;
    private JLabel[]     navItems;
    private int          selectedNav = 0;

    // Navigation labels and corresponding panel keys
    private static final String[] NAV_LABELS = {"Dashboard", "Add Expense", "All Expenses", "Reports"};
    private static final String[] NAV_ICONS  = {"🏠", "➕", "📋", "📊"};
    private static final String[] PANEL_KEYS = {"dashboard", "add_expense", "expenses", "reports"};

    // Panels (lazily references)
    private DashboardPanel    dashboardPanel;
    private AddExpensePanel   addExpensePanel;
    private ExpenseListPanel  expenseListPanel;
    private ReportsPanel      reportsPanel;

    public MainWindow() {
        initUI();
    }

    private void initUI() {
        String userName = SessionManager.getInstance().getCurrentUser().getName();
        setTitle("Smart Expense Tracker – " + userName);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);
        setContentPane(root);

        // Build sidebar and content area
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContentArea(), BorderLayout.CENTER);

        // Start on Dashboard
        showPanel(0);
    }

    // ==============================================================
    //  SIDEBAR
    // ==============================================================

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradient sidebar background
                GradientPaint gp = new GradientPaint(0, 0, UITheme.SIDEBAR_BG,
                        0, getHeight(), new Color(14, 10, 35));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Right border
                g2.setColor(UITheme.CARD_BORDER);
                g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());
            }
        };
        sidebar.setPreferredSize(new Dimension(UITheme.SIDEBAR_WIDTH, 0));
        sidebar.setLayout(new BorderLayout());

        // Top: Logo
        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setBorder(BorderFactory.createEmptyBorder(24, 20, 20, 16));

        JLabel logoIcon = new JLabel("💰");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        logoIcon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appName = new JLabel("Expense Tracker");
        appName.setFont(UITheme.FONT_SUBHEADING);
        appName.setForeground(UITheme.TEXT_PRIMARY);
        appName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel version = new JLabel("v1.0  Smart Edition");
        version.setFont(UITheme.FONT_SMALL);
        version.setForeground(UITheme.TEXT_MUTED);
        version.setAlignmentX(Component.LEFT_ALIGNMENT);

        topSection.add(logoIcon);
        topSection.add(Box.createVerticalStrut(6));
        topSection.add(appName);
        topSection.add(version);
        topSection.add(Box.createVerticalStrut(28));

        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.CARD_BORDER);
        sep.setMaximumSize(new Dimension(UITheme.SIDEBAR_WIDTH, 1));
        topSection.add(sep);
        topSection.add(Box.createVerticalStrut(12));

        sidebar.add(topSection, BorderLayout.NORTH);

        // Middle: Nav items
        JPanel navSection = buildNavSection();
        sidebar.add(navSection, BorderLayout.CENTER);

        // Bottom: User info + Logout
        JPanel bottomSection = buildSidebarBottom();
        sidebar.add(bottomSection, BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel buildNavSection() {
        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        navItems = new JLabel[NAV_LABELS.length];

        for (int i = 0; i < NAV_LABELS.length; i++) {
            final int idx = i;
            JLabel item = createNavItem(NAV_ICONS[i], NAV_LABELS[i], false);
            navItems[i] = item;

            item.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { showPanel(idx); }
                @Override public void mouseEntered(MouseEvent e) {
                    if (selectedNav != idx) item.setBackground(UITheme.BG_LIGHT);
                }
                @Override public void mouseExited(MouseEvent e) {
                    if (selectedNav != idx) item.setBackground(new Color(0,0,0,0));
                }
            });

            nav.add(item);
            nav.add(Box.createVerticalStrut(4));
        }

        return nav;
    }

    private JLabel createNavItem(String icon, String label, boolean active) {
        JLabel lbl = new JLabel(icon + "   " + label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getBackground().getAlpha() > 0) {
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                super.paintComponent(g);
            }
        };
        lbl.setFont(UITheme.FONT_BODY);
        lbl.setForeground(active ? UITheme.TEXT_PRIMARY : UITheme.TEXT_SECONDARY);
        lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lbl.setOpaque(false);
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        lbl.setMaximumSize(new Dimension(UITheme.SIDEBAR_WIDTH, 44));
        lbl.setPreferredSize(new Dimension(UITheme.SIDEBAR_WIDTH - 24, 44));
        return lbl;
    }

    private JPanel buildSidebarBottom() {
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(BorderFactory.createEmptyBorder(12, 16, 24, 16));

        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.CARD_BORDER);
        sep.setMaximumSize(new Dimension(UITheme.SIDEBAR_WIDTH, 1));
        bottom.add(sep);
        bottom.add(Box.createVerticalStrut(14));

        // Budget info
        double budget = SessionManager.getInstance().getCurrentUser().getMonthlyBudget();
        String budgetText = budget > 0 ? "Budget: ₹" + String.format("%.0f", budget) : "No budget set";
        JLabel budgetLbl = new JLabel("💰 " + budgetText);
        budgetLbl.setFont(UITheme.FONT_SMALL);
        budgetLbl.setForeground(UITheme.TEXT_SECONDARY);
        budgetLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(budgetLbl);
        bottom.add(Box.createVerticalStrut(10));

        // User name/email
        String name  = SessionManager.getInstance().getCurrentUser().getName();
        String email = SessionManager.getInstance().getCurrentUser().getEmail();

        JLabel nameLbl = new JLabel("👤 " + name);
        nameLbl.setFont(UITheme.FONT_BOLD);
        nameLbl.setForeground(UITheme.TEXT_PRIMARY);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emailLbl = new JLabel(email);
        emailLbl.setFont(UITheme.FONT_SMALL);
        emailLbl.setForeground(UITheme.TEXT_MUTED);
        emailLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        bottom.add(nameLbl);
        bottom.add(Box.createVerticalStrut(2));
        bottom.add(emailLbl);
        bottom.add(Box.createVerticalStrut(16));

        // Logout button
        RoundedButton logoutBtn = new RoundedButton("🚪  Logout", RoundedButton.Style.GHOST);
        logoutBtn.setFont(UITheme.FONT_SMALL);
        logoutBtn.setForeground(UITheme.ACCENT_RED);
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        logoutBtn.addActionListener(e -> handleLogout());
        bottom.add(logoutBtn);

        return bottom;
    }

    // ==============================================================
    //  CONTENT AREA
    // ==============================================================

    private JPanel buildContentArea() {
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UITheme.BG_MEDIUM);

        // Instantiate all panels
        dashboardPanel   = new DashboardPanel(this);
        addExpensePanel  = new AddExpensePanel(this);
        expenseListPanel = new ExpenseListPanel(this);
        reportsPanel     = new ReportsPanel();

        contentArea.add(dashboardPanel,   PANEL_KEYS[0]);
        contentArea.add(addExpensePanel,  PANEL_KEYS[1]);
        contentArea.add(expenseListPanel, PANEL_KEYS[2]);
        contentArea.add(reportsPanel,     PANEL_KEYS[3]);

        return contentArea;
    }

    // ==============================================================
    //  NAVIGATION
    // ==============================================================

    /** Switches the displayed panel and updates sidebar highlights. */
    public void showPanel(int idx) {
        selectedNav = idx;
        cardLayout.show(contentArea, PANEL_KEYS[idx]);
        updateNavHighlight();

        // Refresh panel data when switching
        switch (idx) {
            case 0: dashboardPanel.refresh();   break;
            case 2: expenseListPanel.refresh(); break;
            case 3: reportsPanel.refresh();     break;
        }
    }

    private void updateNavHighlight() {
        for (int i = 0; i < navItems.length; i++) {
            if (i == selectedNav) {
                navItems[i].setForeground(UITheme.TEXT_PRIMARY);
                navItems[i].setBackground(UITheme.ACCENT);
                navItems[i].setFont(UITheme.FONT_BOLD);
            } else {
                navItems[i].setForeground(UITheme.TEXT_SECONDARY);
                navItems[i].setBackground(new Color(0, 0, 0, 0));
                navItems[i].setFont(UITheme.FONT_BODY);
            }
            navItems[i].repaint();
        }
    }

    /** Called after adding an expense – refreshes dashboard. */
    public void onExpenseAdded() {
        dashboardPanel.refresh();
        expenseListPanel.refresh();
        showPanel(0);
    }

    // ==============================================================
    //  LOGOUT
    // ==============================================================

    private void handleLogout() {
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        if (result == JOptionPane.YES_OPTION) {
            new AuthService().logout();
            dispose();
            new LoginScreen().setVisible(true);
        }
    }

    private void confirmExit() {
        int result = JOptionPane.showConfirmDialog(this,
            "Exit Smart Expense Tracker?",
            "Confirm Exit",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        if (result == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
