package com.hotel.ui;

import com.hotel.model.*;
import com.hotel.service.HotelService;
import com.hotel.util.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardPanel extends JPanel {

    private HotelService hotel;
    private JLabel totalRoomsVal, availableVal, bookedVal, revenueVal;
    private JPanel recentPanel;

    public DashboardPanel(HotelService hotel) {
        this.hotel = hotel;
        setBackground(Theme.BG_BASE);
        setLayout(new BorderLayout(0, 0));
        build();
    }

    private void build() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Theme.BG_BASE);
        content.setBorder(new EmptyBorder(32, 36, 32, 36));

        // Hero header
        JPanel hero = buildHero();
        content.add(hero);
        content.add(Box.createVerticalStrut(32));

        // Stat cards
        JPanel statsRow = buildStatsRow();
        content.add(statsRow);
        content.add(Box.createVerticalStrut(32));

        // Room availability grid
        JPanel gridSection = buildRoomGrid();
        content.add(gridSection);
        content.add(Box.createVerticalStrut(32));

        // Recent bookings
        JPanel recent = buildRecentBookings();
        content.add(recent);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBackground(Theme.BG_BASE);
        scroll.getViewport().setBackground(Theme.BG_BASE);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildHero() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(30, 25, 10),
                        getWidth(), getHeight(), new Color(15, 20, 35));
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                g2.setColor(new Color(Theme.GOLD.getRed(), Theme.GOLD.getGreen(), Theme.GOLD.getBlue(), 25));
                g2.setStroke(new BasicStroke(1));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 20, 20));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setLayout(new BorderLayout(20, 0));
        p.setBorder(new EmptyBorder(28, 32, 28, 32));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        JPanel left = new JPanel(new BorderLayout(0, 6));
        left.setOpaque(false);
        JLabel title = new JLabel("🏨  Grand Azure Hotel");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Theme.GOLD);
        JLabel sub = new JLabel("Luxury Redefined · Reservation Management System");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_SECONDARY);
        left.add(title, BorderLayout.NORTH);
        left.add(sub, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(0, 4));
        right.setOpaque(false);
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM dd yyyy"));
        JLabel dateLbl = new JLabel(today);
        dateLbl.setFont(Theme.FONT_SMALL);
        dateLbl.setForeground(Theme.TEXT_SECONDARY);
        dateLbl.setHorizontalAlignment(SwingConstants.RIGHT);
        JLabel occLbl = new JLabel(String.format("Occupancy: %.0f%%",
                (double) hotel.getBookedRooms() / hotel.getTotalRooms() * 100));
        occLbl.setFont(Theme.FONT_HEADING);
        occLbl.setForeground(Theme.TEAL);
        occLbl.setHorizontalAlignment(SwingConstants.RIGHT);
        right.add(occLbl, BorderLayout.NORTH);
        right.add(dateLbl, BorderLayout.CENTER);

        p.add(left, BorderLayout.CENTER);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        row.add(UIHelper.makeStatCard(String.valueOf(hotel.getTotalRooms()), "TOTAL ROOMS", Theme.BLUE));
        row.add(UIHelper.makeStatCard(String.valueOf(hotel.getAvailableRooms()), "AVAILABLE", Theme.GREEN));
        row.add(UIHelper.makeStatCard(String.valueOf(hotel.getBookedRooms()), "OCCUPIED", Theme.GOLD));
        row.add(UIHelper.makeStatCard(String.format("₹%.0f", hotel.getTotalRevenue()), "REVENUE", Theme.TEAL));
        return row;
    }

    private JPanel buildRoomGrid() {
        JPanel section = new JPanel(new BorderLayout(0, 16));
        section.setOpaque(false);
        section.add(UIHelper.makeSectionHeader("Room Availability", "Live status of all rooms"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 7, 10, 10));
        grid.setOpaque(false);

        for (Room room : hotel.getAllRooms().values()) {
            grid.add(buildRoomTile(room));
        }

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        legend.setOpaque(false);
        legend.add(makeLegendDot(Theme.GREEN, "Available"));
        legend.add(makeLegendDot(Theme.RED, "Occupied"));
        legend.add(makeLegendDot(Theme.STANDARD_CLR, "Standard"));
        legend.add(makeLegendDot(Theme.DELUXE_CLR, "Deluxe"));
        legend.add(makeLegendDot(Theme.SUITE_CLR, "Suite"));

        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setOpaque(false);
        wrapper.add(grid, BorderLayout.CENTER);
        wrapper.add(legend, BorderLayout.SOUTH);
        section.add(wrapper, BorderLayout.CENTER);
        return section;
    }

    private JPanel buildRoomTile(Room room) {
        Color catColor = switch (room.getCategory()) {
            case STANDARD -> Theme.STANDARD_CLR;
            case DELUXE   -> Theme.DELUXE_CLR;
            case SUITE    -> Theme.SUITE_CLR;
        };
        boolean avail = room.isAvailable();
        Color statusColor = avail ? Theme.GREEN : Theme.RED;

        JPanel tile = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setColor(new Color(catColor.getRed(), catColor.getGreen(), catColor.getBlue(), 40));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), 5, 4, 4));
                g2.setColor(new Color(catColor.getRed(), catColor.getGreen(), catColor.getBlue(), 60));
                g2.setStroke(new BasicStroke(0.8f));
                g2.draw(new RoundRectangle2D.Float(0.4f, 0.4f, getWidth()-0.8f, getHeight()-0.8f, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tile.setOpaque(false);
        tile.setLayout(new BorderLayout(0, 2));
        tile.setBorder(new EmptyBorder(8, 8, 8, 8));
        tile.setPreferredSize(new Dimension(110, 80));

        JLabel numLbl = UIHelper.makeLabel("  " + room.getRoomNumber(), Theme.FONT_HEADING, Theme.TEXT_PRIMARY);
        JLabel statusDot = new JLabel("●");
        statusDot.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        statusDot.setForeground(statusColor);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(numLbl, BorderLayout.WEST);
        topRow.add(statusDot, BorderLayout.EAST);

        JLabel catLbl = UIHelper.makeLabel("  " + room.getCategory().name(), Theme.FONT_SMALL, catColor);
        JLabel priceLbl = UIHelper.makeLabel("  ₹" + (int)room.getPricePerNight(), Theme.FONT_SMALL, Theme.TEXT_SECONDARY);

        tile.add(topRow, BorderLayout.NORTH);
        tile.add(catLbl, BorderLayout.CENTER);
        tile.add(priceLbl, BorderLayout.SOUTH);
        return tile;
    }

    private JPanel buildRecentBookings() {
        JPanel section = new JPanel(new BorderLayout(0, 16));
        section.setOpaque(false);
        section.add(UIHelper.makeSectionHeader("Recent Bookings", "Latest 5 reservations"), BorderLayout.NORTH);

        String[] cols = {"Booking ID", "Guest", "Room", "Check-In", "Check-Out", "Amount", "Status"};
        JTable table = UIHelper.makeTable(cols);
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();

        List<Booking> recent = hotel.getAllBookings().stream()
                .sorted((a, b) -> b.getBookedOn().compareTo(a.getBookedOn()))
                .limit(5).collect(Collectors.toList());

        for (Booking b : recent) {
            model.addRow(new Object[]{
                b.getBookingId(), b.getGuest().getName(),
                "Room " + b.getRoom().getRoomNumber(),
                b.getCheckIn(), b.getCheckOut(),
                "₹" + String.format("%.0f", b.getTotalAmount()),
                b.getStatusIcon() + " " + b.getStatus()
            });
        }

        if (recent.isEmpty()) {
            model.addRow(new Object[]{"—", "No bookings yet", "—", "—", "—", "—", "—"});
        }

        JScrollPane sp = UIHelper.makeScrollPane(table);
        sp.setPreferredSize(new Dimension(0, 240));
        section.add(sp, BorderLayout.CENTER);
        return section;
    }

    private JPanel makeLegendDot(Color color, String label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        JLabel dot = new JLabel("●");
        dot.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dot.setForeground(color);
        JLabel lbl = UIHelper.makeLabel(label, Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        p.add(dot); p.add(lbl);
        return p;
    }

    public void refresh() {
        removeAll();
        build();
        revalidate();
        repaint();
    }
}
