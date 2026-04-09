package com.hotel.ui;

import com.hotel.service.*;
import com.hotel.util.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;

public class MainWindow extends JFrame {

    private HotelService hotel;
    private FileService fileService;

    private JPanel contentArea;
    private DashboardPanel dashboardPanel;
    private BookingPanel bookingPanel;
    private ManagePanel managePanel;

    private JButton[] navButtons;
    private int activeNav = 0;

    public MainWindow() {
        hotel       = new HotelService();
        fileService = new FileService();
        fileService.loadAll(hotel);

        setTitle("Grand Azure Hotel — Reservation System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1380, 820);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_BASE);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                fileService.saveAll(hotel);
                System.exit(0);
            }
        });

        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);

        setVisible(true);
        switchTo(0);
    }

    // ── SIDEBAR ──
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, Theme.BG_SIDEBAR,
                        0, getHeight(), new Color(8, 10, 18));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Theme.BORDER);
                g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setLayout(new BorderLayout());

        // Logo section
        JPanel logoSection = new JPanel(new BorderLayout());
        logoSection.setOpaque(false);
        logoSection.setBorder(new EmptyBorder(28, 24, 20, 24));

        JLabel logoIcon = new JLabel("🏨");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        JLabel logoName = UIHelper.makeLabel("GRAND AZURE", new Font("Segoe UI", Font.BOLD, 13), Theme.GOLD);
        JLabel logoSub  = UIHelper.makeLabel("Hotel & Resorts", Theme.FONT_SMALL, Theme.TEXT_MUTED);

        JPanel logoText = new JPanel(new BorderLayout(0, 2));
        logoText.setOpaque(false);
        logoText.add(logoName, BorderLayout.NORTH);
        logoText.add(logoSub,  BorderLayout.CENTER);

        JPanel logoRow = new JPanel(new BorderLayout(12, 0));
        logoRow.setOpaque(false);
        logoRow.add(logoIcon, BorderLayout.WEST);
        logoRow.add(logoText, BorderLayout.CENTER);
        logoSection.add(logoRow, BorderLayout.CENTER);

        JSeparator sep = UIHelper.makeDivider();
        sep.setBorder(new EmptyBorder(0, 16, 0, 16));
        logoSection.add(sep, BorderLayout.SOUTH);

        // Nav buttons
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setOpaque(false);
        nav.setBorder(new EmptyBorder(16, 12, 16, 12));

        String[][] navItems = {
            {"🏠", "Dashboard",     "Overview & stats"},
            {"📅", "New Booking",   "Reserve a room"},
            {"📋", "Manage",        "View & manage bookings"},
        };

        navButtons = new JButton[navItems.length];
        for (int i = 0; i < navItems.length; i++) {
            final int idx = i;
            navButtons[i] = buildNavButton(navItems[i][0], navItems[i][1], navItems[i][2]);
            navButtons[i].addActionListener(e -> switchTo(idx));
            nav.add(navButtons[i]);
            nav.add(Box.createVerticalStrut(4));
        }

        // Bottom user panel
        JPanel bottomPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.BORDER);
                g2.drawLine(0, 0, getWidth(), 0);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new BorderLayout(10, 0));
        bottomPanel.setBorder(new EmptyBorder(14, 20, 20, 20));

        JLabel userIcon = new JLabel("👤");
        userIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel userName = UIHelper.makeLabel("Admin", Theme.FONT_HEADING, Theme.TEXT_PRIMARY);
        JLabel userRole = UIHelper.makeLabel("Hotel Manager", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        JPanel userInfo = new JPanel(new BorderLayout(0, 2));
        userInfo.setOpaque(false);
        userInfo.add(userName, BorderLayout.NORTH);
        userInfo.add(userRole, BorderLayout.CENTER);
        bottomPanel.add(userIcon, BorderLayout.WEST);
        bottomPanel.add(userInfo, BorderLayout.CENTER);

        JPanel topArea = new JPanel(new BorderLayout());
        topArea.setOpaque(false);
        topArea.add(logoSection, BorderLayout.NORTH);
        topArea.add(nav, BorderLayout.CENTER);

        sidebar.add(topArea, BorderLayout.CENTER);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton buildNavButton(String icon, String label, String sub) {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover() || getClientProperty("active") != null) {
                    Color ac = getClientProperty("active") != null
                            ? new Color(Theme.GOLD.getRed(), Theme.GOLD.getGreen(), Theme.GOLD.getBlue(), 18)
                            : new Color(255, 255, 255, 8);
                    g2.setColor(ac);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                    if (getClientProperty("active") != null) {
                        g2.setColor(new Color(Theme.GOLD.getRed(), Theme.GOLD.getGreen(), Theme.GOLD.getBlue(), 80));
                        g2.fillRoundRect(0, (getHeight()-28)/2, 3, 28, 3, 3);
                    }
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setLayout(new BorderLayout(12, 0));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JLabel ic = new JLabel(icon);
        ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));

        JPanel txt = new JPanel(new BorderLayout(0, 1));
        txt.setOpaque(false);
        JLabel lbl = UIHelper.makeLabel(label, Theme.FONT_HEADING, Theme.TEXT_PRIMARY);
        JLabel slbl = UIHelper.makeLabel(sub, Theme.FONT_SMALL, Theme.TEXT_MUTED);
        txt.add(lbl, BorderLayout.NORTH);
        txt.add(slbl, BorderLayout.CENTER);

        btn.add(ic, BorderLayout.WEST);
        btn.add(txt, BorderLayout.CENTER);
        return btn;
    }

    private JPanel buildContent() {
        contentArea = new JPanel(new CardLayout());
        contentArea.setBackground(Theme.BG_BASE);

        dashboardPanel = new DashboardPanel(hotel);
        bookingPanel   = new BookingPanel(hotel, this::onBookingChanged);
        managePanel    = new ManagePanel(hotel, this::onBookingChanged);

        contentArea.add(dashboardPanel, "dashboard");
        contentArea.add(bookingPanel,   "booking");
        contentArea.add(managePanel,    "manage");
        return contentArea;
    }

    private void switchTo(int idx) {
        activeNav = idx;
        for (int i = 0; i < navButtons.length; i++) {
            navButtons[i].putClientProperty("active", i == idx ? Boolean.TRUE : null);
            navButtons[i].repaint();
        }
        CardLayout cl = (CardLayout) contentArea.getLayout();
        switch (idx) {
            case 0 -> { dashboardPanel.refresh(); cl.show(contentArea, "dashboard"); }
            case 1 -> cl.show(contentArea, "booking");
            case 2 -> { managePanel.refreshTable(); cl.show(contentArea, "manage"); }
        }
    }

    private void onBookingChanged() {
        fileService.saveAll(hotel);
        dashboardPanel.refresh();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new MainWindow();
        });
    }
}
