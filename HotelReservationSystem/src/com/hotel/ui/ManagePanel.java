package com.hotel.ui;

import com.hotel.model.*;
import com.hotel.service.HotelService;
import com.hotel.util.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

public class ManagePanel extends JPanel {

    private HotelService hotel;
    private Runnable onChanged;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public ManagePanel(HotelService hotel, Runnable onChanged) {
        this.hotel = hotel;
        this.onChanged = onChanged;
        setBackground(Theme.BG_BASE);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(Theme.BG_BASE);
        content.setBorder(new EmptyBorder(32, 36, 32, 36));

        content.add(buildTopBar(), BorderLayout.NORTH);
        content.add(buildTable(), BorderLayout.CENTER);
        content.add(buildActionBar(), BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
        refreshTable();
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setOpaque(false);

        JPanel left = new JPanel(new BorderLayout(0, 4));
        left.setOpaque(false);
        left.add(UIHelper.makeLabel("Manage Bookings", Theme.FONT_TITLE, Theme.TEXT_PRIMARY), BorderLayout.NORTH);
        left.add(UIHelper.makeLabel("View, search, check-in, check-out and cancel reservations",
                Theme.FONT_SMALL, Theme.TEXT_SECONDARY), BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        searchField = UIHelper.makeField("Search booking ID or guest name...");
        searchField.setPreferredSize(new Dimension(280, 38));
        JButton searchBtn = UIHelper.makeButton("🔍", Theme.TEAL_DIM, Color.WHITE);
        searchBtn.addActionListener(e -> doSearch());

        JButton refreshBtn = UIHelper.makeButton("↻  Refresh", Theme.BG_CARD, Theme.TEXT_SECONDARY);
        refreshBtn.addActionListener(e -> refreshTable());

        right.add(searchField);
        right.add(searchBtn);
        right.add(refreshBtn);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildTable() {
        String[] cols = {"Booking ID", "Guest Name", "Phone", "Room", "Category",
                         "Check-In", "Check-Out", "Nights", "Amount", "Payment", "Status"};
        table = UIHelper.makeTable(cols);
        tableModel = (DefaultTableModel) table.getModel();

        // Column widths
        int[] widths = {100, 140, 110, 70, 90, 100, 100, 60, 100, 110, 120};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = UIHelper.makeScrollPane(table);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildActionBar() {
        JPanel bar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setColor(Theme.BORDER);
                g2.draw(new RoundRectangle2D.Float(0.4f, 0.4f, getWidth()-0.8f, getHeight()-0.8f, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        bar.setOpaque(false);
        bar.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 12));

        JButton checkInBtn  = UIHelper.makeButton("🏨  Check In",   new Color(0, 120, 100), Color.WHITE);
        JButton checkOutBtn = UIHelper.makeButton("🚪  Check Out",  new Color(80, 60, 0),   Theme.GOLD);
        JButton cancelBtn   = UIHelper.makeButton("❌  Cancel",     new Color(120, 30, 30), Color.WHITE);
        JButton detailsBtn  = UIHelper.makeButton("📋  View Details", Theme.BG_INPUT,       Theme.TEXT_PRIMARY);

        checkInBtn.addActionListener(e  -> doAction("checkin"));
        checkOutBtn.addActionListener(e -> doAction("checkout"));
        cancelBtn.addActionListener(e   -> doAction("cancel"));
        detailsBtn.addActionListener(e  -> doAction("details"));

        bar.add(checkInBtn);
        bar.add(checkOutBtn);
        bar.add(cancelBtn);
        bar.add(detailsBtn);

        JLabel hint = UIHelper.makeLabel("  Select a booking row first", Theme.FONT_SMALL, Theme.TEXT_MUTED);
        bar.add(hint);
        return bar;
    }

    private void doSearch() {
        String q = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        for (Booking b : hotel.getAllBookings()) {
            if (b.getBookingId().toLowerCase().contains(q)
                    || b.getGuest().getName().toLowerCase().contains(q)
                    || b.getGuest().getPhone().contains(q)) {
                addBookingRow(b);
            }
        }
    }

    private void doAction(String action) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a booking first!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String bookingId = tableModel.getValueAt(row, 0).toString();
        Booking booking  = hotel.findBooking(bookingId);
        if (booking == null) return;

        switch (action) {
            case "checkin" -> {
                if (hotel.checkIn(bookingId)) {
                    JOptionPane.showMessageDialog(this, "✅ Checked in: " + booking.getGuest().getName()
                            + "\nRoom: " + booking.getRoom().getRoomNumber(), "Check-In", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Cannot check in — booking must be CONFIRMED.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            case "checkout" -> {
                if (hotel.checkOut(bookingId)) {
                    JOptionPane.showMessageDialog(this, "🚪 Checked out: " + booking.getGuest().getName()
                            + "\nRoom " + booking.getRoom().getRoomNumber() + " is now available.", "Check-Out", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Cannot check out — guest must be CHECKED IN.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            case "cancel" -> {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Cancel booking " + bookingId + "?\nRefund of ₹" + String.format("%.2f", booking.getTotalAmount()) + " will be processed.",
                        "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (hotel.cancelBooking(bookingId)) {
                        JOptionPane.showMessageDialog(this, "❌ Booking cancelled.\n Refund initiated.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Cannot cancel — already cancelled or checked out.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
            case "details" -> showDetails(booking);
        }
        refreshTable();
        onChanged.run();
    }

    private void showDetails(Booking b) {
        String details = String.format("""
                ╔══════════════════════════════════════╗
                   BOOKING DETAILS
                ╚══════════════════════════════════════╝
                
                Booking ID    : %s
                Status        : %s %s
                Booked On     : %s
                
                ── GUEST ──────────────────────────────
                Name          : %s
                Email         : %s
                Phone         : %s
                ID Proof      : %s
                
                ── ROOM ───────────────────────────────
                Room Number   : %d
                Category      : %s
                Amenities     : %s
                
                ── STAY ───────────────────────────────
                Check-In      : %s
                Check-Out     : %s
                Nights        : %d
                Guests        : %d
                
                ── PAYMENT ────────────────────────────
                Method        : %s
                Base Amount   : ₹%.2f
                Tax (18%%)     : ₹%.2f
                TOTAL         : ₹%.2f
                Payment Status: %s
                """,
                b.getBookingId(), b.getStatusIcon(), b.getStatus(), b.getBookedOn(),
                b.getGuest().getName(), b.getGuest().getEmail(),
                b.getGuest().getPhone(), b.getGuest().getIdProof(),
                b.getRoom().getRoomNumber(), b.getRoom().getCategory(),
                b.getRoom().getAmenities(),
                b.getCheckIn(), b.getCheckOut(), b.getNights(), b.getGuests(),
                b.getPaymentMethod(),
                b.getTotalAmount() - b.getTaxAmount(), b.getTaxAmount(),
                b.getTotalAmount(), b.getPaymentStatus());

        JTextArea ta = new JTextArea(details);
        ta.setFont(new Font("Consolas", Font.PLAIN, 13));
        ta.setEditable(false);
        ta.setBackground(Theme.BG_CARD);
        ta.setForeground(Theme.TEXT_PRIMARY);
        ta.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(480, 520));
        JOptionPane.showMessageDialog(this, sp, "Booking Details — " + b.getBookingId(), JOptionPane.PLAIN_MESSAGE);
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (Booking b : hotel.getAllBookings()) addBookingRow(b);
    }

    private void addBookingRow(Booking b) {
        tableModel.addRow(new Object[]{
            b.getBookingId(), b.getGuest().getName(), b.getGuest().getPhone(),
            "Room " + b.getRoom().getRoomNumber(),
            b.getRoom().getCategory(),
            b.getCheckIn(), b.getCheckOut(), b.getNights() + "N",
            "₹" + String.format("%.0f", b.getTotalAmount()),
            b.getPaymentMethod(),
            b.getStatusIcon() + " " + b.getStatus()
        });
    }
}
