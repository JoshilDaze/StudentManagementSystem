package com.sias.view;

import com.sias.controller.StudentController;
import com.sias.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * MainFrame – the top-level JFrame that hosts the sidebar navigation
 * and the main content CardLayout panel.
 */
public class MainFrame extends JFrame {

    // ── Card names ────────────────────────────────────────────
    private static final String CARD_DASHBOARD = "dashboard";
    private static final String CARD_STUDENTS  = "students";
    private static final String CARD_REPORTS   = "reports";

    private final StudentController controller;

    private CardLayout cardLayout;
    private JPanel     cardPanel;
    private DashboardPanel dashboardPanel;
    private StudentListPanel studentListPanel;
    private ReportsPanel reportsPanel;

    private JLabel lblClock;
    private JButton activeSidebarBtn;

    public MainFrame(StudentController controller) {
        super("SIAS – Student Information & Administration System");
        this.controller = controller;
        initFrame();
        buildUI();
        startClock();
        showCard(CARD_DASHBOARD, null);
    }

    // ── Frame setup ───────────────────────────────────────────

    private void initFrame() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        // App icon (coloured square if no icon file)
        try { setIconImage(UIManager.getIcon("FileView.computerIcon").toString() != null
            ? Toolkit.getDefaultToolkit().createImage(new byte[0]) : null); }
        catch (Exception ignored) {}
    }

    // ── UI Construction ───────────────────────────────────────

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_MAIN);

        root.add(buildTopBar(),  BorderLayout.NORTH);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);

        setContentPane(root);
    }

    // ── Top bar ───────────────────────────────────────────────

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.PRIMARY_DARK);
        bar.setPreferredSize(new Dimension(0, UITheme.TOPBAR_HEIGHT));
        bar.setBorder(new EmptyBorder(0, 20, 0, 20));

        // Logo + title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setBackground(UITheme.PRIMARY_DARK);
        left.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel logoIcon = new JLabel("🎓");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));

        JLabel appName = new JLabel("SIAS");
        appName.setFont(UITheme.FONT_TITLE);
        appName.setForeground(UITheme.TEXT_WHITE);

        JLabel tagline = new JLabel("Student Information & Administration System");
        tagline.setFont(UITheme.FONT_SMALL);
        tagline.setForeground(new Color(0x7F8DBF));

        left.add(logoIcon);
        left.add(appName);
        left.add(tagline);

        // Right: clock + db info
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setBackground(UITheme.PRIMARY_DARK);
        right.setBorder(new EmptyBorder(10, 0, 10, 0));

        lblClock = new JLabel();
        lblClock.setFont(UITheme.FONT_SMALL);
        lblClock.setForeground(new Color(0x9BA9D0));

        JLabel dbLabel = new JLabel("DB: " + com.sias.model.DatabaseConnection.getDatabase());
        dbLabel.setFont(UITheme.FONT_SMALL);
        dbLabel.setForeground(new Color(0x9BA9D0));

        right.add(dbLabel);
        right.add(new JSeparator(SwingConstants.VERTICAL));
        right.add(lblClock);

        bar.add(left,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Sidebar ───────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(UITheme.SIDEBAR_WIDTH, 0));
        sidebar.setBorder(new EmptyBorder(24, 0, 24, 0));

        sidebar.add(buildNavItem("📊", "Dashboard",  CARD_DASHBOARD));
        sidebar.add(buildNavItem("👨‍🎓", "Students",  CARD_STUDENTS));
        sidebar.add(buildNavItem("📄", "Reports",    CARD_REPORTS));
        sidebar.add(Box.createVerticalGlue());

        // Version footer
        JLabel ver = new JLabel("SIAS v1.0  |  MVC + Swing", SwingConstants.CENTER);
        ver.setFont(UITheme.FONT_SMALL);
        ver.setForeground(new Color(0x4A5680));
        ver.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(ver);
        return sidebar;
    }

    private JButton buildNavItem(String icon, String label, String card) {
        JButton btn = new JButton(icon + "  " + label) {
            @Override protected void paintComponent(Graphics g) {
                if (getClientProperty("active") == Boolean.TRUE) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(UITheme.PRIMARY);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    // Left accent bar
                    g2.setColor(UITheme.ACCENT);
                    g2.fillRect(0, 0, 4, getHeight());
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(new Color(0xC5CEDF));
        btn.setBackground(UITheme.BG_SIDEBAR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 24, 12, 24));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (btn.getClientProperty("active") != Boolean.TRUE)
                    btn.setForeground(UITheme.TEXT_WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (btn.getClientProperty("active") != Boolean.TRUE)
                    btn.setForeground(new Color(0xC5CEDF));
            }
        });

        btn.addActionListener(e -> showCard(card, btn));
        return btn;
    }

    // ── Content area (CardLayout) ─────────────────────────────

    private JPanel buildContent() {
        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        cardPanel.setBackground(UITheme.BG_MAIN);

        dashboardPanel  = new DashboardPanel(controller);
        studentListPanel = new StudentListPanel(controller, this);
        reportsPanel    = new ReportsPanel(controller);

        cardPanel.add(dashboardPanel,   CARD_DASHBOARD);
        cardPanel.add(studentListPanel, CARD_STUDENTS);
        cardPanel.add(reportsPanel,     CARD_REPORTS);
        return cardPanel;
    }

    // ── Navigation ────────────────────────────────────────────

    private void showCard(String card, JButton sourceBtn) {
        cardLayout.show(cardPanel, card);

        // Update sidebar highlights
        if (sourceBtn != null) {
            if (activeSidebarBtn != null) {
                activeSidebarBtn.putClientProperty("active", false);
                activeSidebarBtn.setForeground(new Color(0xC5CEDF));
                activeSidebarBtn.repaint();
            }
            activeSidebarBtn = sourceBtn;
            sourceBtn.putClientProperty("active", true);
            sourceBtn.setForeground(UITheme.TEXT_WHITE);
            sourceBtn.repaint();
        }

        // Refresh on navigation
        if (CARD_DASHBOARD.equals(card)) dashboardPanel.refresh();
    }

    // ── Public API for child panels ───────────────────────────

    public void refreshDashboard() {
        dashboardPanel.refresh();
    }

    // ── Clock ─────────────────────────────────────────────────

    private void startClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy  HH:mm:ss");
        Timer timer = new Timer(1000, e -> lblClock.setText(LocalDateTime.now().format(fmt)));
        timer.setInitialDelay(0);
        timer.start();
    }
}
