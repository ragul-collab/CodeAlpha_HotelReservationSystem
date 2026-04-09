package com.hotel.ui;

import com.hotel.model.*;
import com.hotel.service.HotelService;
import com.hotel.util.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BookingPanel extends JPanel {

    private HotelService hotel;
    private Runnable onBookingChanged;

    // Search fields
    private JComboBox<String> categoryCombo;
    private JTextField checkInField, checkOutField;
    private JSpinner guestsSpinner;
    private JTable resultsTable;
    private DefaultTableModel resultsModel;

    // Book form
    private JTextField nameField, emailField, phoneField, idField;
    private JComboBox<String> paymentCombo;
    private JLabel selectedRoomLabel, totalLabel;
    private int selectedRoomNumber = -1;

    public BookingPanel(HotelService hotel, Runnable onBookingChanged) {
        this.hotel = hotel;
        this.onBookingChanged = onBookingChanged;
        setBackground(Theme.BG_BASE);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        JPanel content = new JPanel(new GridLayout(1, 2, 20, 0));
        content.setBackground(Theme.BG_BASE);
        content.setBorder(new EmptyBorder(32, 36, 32, 36));

        content.add(buildSearchPanel());
        content.add(buildBookForm());
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildSearchPanel() {
        JPanel p = makeCard();
        p.setLayout(new BorderLayout(0, 16));
        p.setBorder(new EmptyBorder(24, 24, 24, 24));

        p.add(UIHelper.makeSectionHeader("Search Rooms", "Find available rooms"), BorderLayout.NORTH);

        // Filters
        JPanel filters = new JPanel(new GridLayout(0, 1, 0, 12));
        filters.setOpaque(false);

        categoryCombo = UIHelper.makeCombo(new String[]{"All Categories", "STANDARD", "DELUXE", "SUITE"});
        checkInField  = UIHelper.makeField(LocalDate.now().toString());
        checkOutField = UIHelper.makeField(LocalDate.now().plusDays(1).toString());
        guestsSpinner = UIHelper.makeSpinner(1, 4, 1);

        filters.add(makeFormRow("Category", categoryCombo));
        filters.add(makeFormRow("Check-In (YYYY-MM-DD)", checkInField));
        filters.add(makeFormRow("Check-Out (YYYY-MM-DD)", checkOutField));
        filters.add(makeFormRow("Guests", guestsSpinner));

        JButton searchBtn = UIHelper.makeButton("🔍  Search Available Rooms", Theme.TEAL, Color.WHITE);
        searchBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        searchBtn.addActionListener(e -> doSearch());

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(filters, BorderLayout.NORTH);
        top.add(searchBtn, BorderLayout.SOUTH);

        // Results table
        String[] cols = {"Room", "Category", "Price/Night", "Capacity", "Amenities"};
        resultsTable = UIHelper.makeTable(cols);
        resultsModel = (DefaultTableModel) resultsTable.getModel();

        resultsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && resultsTable.getSelectedRow() >= 0) {
                int row = resultsTable.getSelectedRow();
                String val = resultsTable.getValueAt(row, 0).toString().replace("Room ", "");
                selectedRoomNumber = Integer.parseInt(val.trim());
                updateSelectedRoom();
            }
        });

        JScrollPane scroll = UIHelper.makeScrollPane(resultsTable);

        p.add(top, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildBookForm() {
        JPanel p = makeCard();
        p.setLayout(new BorderLayout(0, 16));
        p.setBorder(new EmptyBorder(24, 24, 24, 24));

        p.add(UIHelper.makeSectionHeader("Make Reservation", "Fill guest details to book"), BorderLayout.NORTH);

        // Selected room display
        selectedRoomLabel = UIHelper.makeLabel("No room selected", Theme.FONT_HEADING, Theme.TEXT_MUTED);
        selectedRoomLabel.setBorder(new CompoundBorder(
            new LineBorder(Theme.BORDER, 1, true),
            new EmptyBorder(12, 16, 12, 16)
        ));

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 12));
        form.setOpaque(false);

        nameField    = UIHelper.makeField("Full Name");
        emailField   = UIHelper.makeField("Email Address");
        phoneField   = UIHelper.makeField("Phone Number");
        idField      = UIHelper.makeField("ID Proof (Aadhaar/Passport)");
        paymentCombo = UIHelper.makeCombo(new String[]{"CREDIT_CARD", "DEBIT_CARD", "CASH", "UPI"});

        form.add(makeFormRow("Guest Name *", nameField));
        form.add(makeFormRow("Email *", emailField));
        form.add(makeFormRow("Phone *", phoneField));
        form.add(makeFormRow("ID Proof *", idField));
        form.add(makeFormRow("Payment Method", paymentCombo));

        // Total panel
        JPanel totalPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(Theme.GOLD.getRed(), Theme.GOLD.getGreen(), Theme.GOLD.getBlue(), 15));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(Theme.BORDER_GOLD);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        totalPanel.setOpaque(false);
        totalPanel.setLayout(new BorderLayout());
        totalPanel.setBorder(new EmptyBorder(14, 16, 14, 16));
        totalLabel = UIHelper.makeLabel("Select a room to see total", Theme.FONT_HEADING, Theme.GOLD);
        totalPanel.add(totalLabel);

        JButton bookBtn = UIHelper.makeButton("✅  Confirm Booking", Theme.GOLD, new Color(20, 15, 0));
        bookBtn.addActionListener(e -> doBook());

        JPanel formWrapper = new JPanel(new BorderLayout(0, 14));
        formWrapper.setOpaque(false);
        formWrapper.add(selectedRoomLabel, BorderLayout.NORTH);
        formWrapper.add(form, BorderLayout.CENTER);

        JPanel bottomArea = new JPanel(new BorderLayout(0, 12));
        bottomArea.setOpaque(false);
        bottomArea.add(totalPanel, BorderLayout.NORTH);
        bottomArea.add(bookBtn, BorderLayout.SOUTH);

        p.add(formWrapper, BorderLayout.CENTER);
        p.add(bottomArea, BorderLayout.SOUTH);
        return p;
    }

    private void doSearch() {
        try {
            Room.Category cat = null;
            String sel = (String) categoryCombo.getSelectedItem();
            if (!"All Categories".equals(sel)) cat = Room.Category.valueOf(sel);

            LocalDate ci = LocalDate.parse(checkInField.getText().trim());
            LocalDate co = LocalDate.parse(checkOutField.getText().trim());
            if (!co.isAfter(ci)) { showError("Check-out must be after check-in!"); return; }

            int guests = (int) guestsSpinner.getValue();
            List<Room> available = hotel.searchAvailableRooms(cat, ci, co, guests);

            resultsModel.setRowCount(0);
            for (Room r : available) {
                resultsModel.addRow(new Object[]{
                    "Room " + r.getRoomNumber(),
                    r.getCategoryIcon() + " " + r.getCategory(),
                    "₹" + (int) r.getPricePerNight(),
                    r.getCapacity() + " guests",
                    r.getAmenities()
                });
            }
            if (available.isEmpty()) resultsModel.addRow(new Object[]{"No rooms found", "—", "—", "—", "—"});
        } catch (Exception ex) {
            showError("Invalid date format. Use YYYY-MM-DD");
        }
    }

    private void updateSelectedRoom() {
        try {
            Room r = hotel.getAllRooms().get(selectedRoomNumber);
            if (r == null) return;
            LocalDate ci = LocalDate.parse(checkInField.getText().trim());
            LocalDate co = LocalDate.parse(checkOutField.getText().trim());
            long nights = java.time.temporal.ChronoUnit.DAYS.between(ci, co);
            double base = nights * r.getPricePerNight();
            double tax  = base * 0.18;
            double total = base + tax;

            selectedRoomLabel.setText(r.getCategoryIcon() + "  Room " + r.getRoomNumber()
                    + " — " + r.getCategory() + "  ·  ₹" + (int) r.getPricePerNight() + "/night");
            selectedRoomLabel.setForeground(Theme.TEXT_PRIMARY);
            totalLabel.setText(String.format("₹%.0f  (%d nights · Base ₹%.0f + Tax 18%% ₹%.0f)", total, nights, base, tax));
        } catch (Exception ignored) {}
    }

    private void doBook() {
        if (selectedRoomNumber < 0) { showError("Please select a room first!"); return; }
        if (nameField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()
                || phoneField.getText().trim().isEmpty() || idField.getText().trim().isEmpty()) {
            showError("Please fill all required fields!");
            return;
        }
        try {
            LocalDate ci = LocalDate.parse(checkInField.getText().trim());
            LocalDate co = LocalDate.parse(checkOutField.getText().trim());
            if (!co.isAfter(ci)) { showError("Check-out must be after check-in!"); return; }

            Guest guest = new Guest(nameField.getText().trim(), emailField.getText().trim(),
                    phoneField.getText().trim(), idField.getText().trim());

            Booking.PaymentMethod pm = Booking.PaymentMethod.valueOf(
                    ((String) paymentCombo.getSelectedItem()).replace(" ", "_"));

            Booking booking = hotel.createBooking(guest, selectedRoomNumber, ci, co, pm,
                    (int) guestsSpinner.getValue());

            if (booking == null) { showError("Room is no longer available!"); return; }

            showSuccess("Booking Confirmed!\n\nBooking ID: " + booking.getBookingId()
                    + "\nGuest: " + guest.getName()
                    + "\nRoom: " + booking.getRoom().getRoomNumber()
                    + "\nCheck-in: " + ci + "  →  Check-out: " + co
                    + "\nTotal: ₹" + String.format("%.2f", booking.getTotalAmount())
                    + "\nPayment: " + pm + "  ✅  PAID");

            clearForm();
            onBookingChanged.run();
        } catch (Exception ex) {
            showError("Invalid date format. Use YYYY-MM-DD");
        }
    }

    private void clearForm() {
        nameField.setText(""); emailField.setText("");
        phoneField.setText(""); idField.setText("");
        selectedRoomNumber = -1;
        selectedRoomLabel.setText("No room selected");
        selectedRoomLabel.setForeground(Theme.TEXT_MUTED);
        totalLabel.setText("Select a room to see total");
        resultsTable.clearSelection();
    }

    private JPanel makeFormRow(String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        JLabel lbl = UIHelper.makeLabel(label, Theme.FONT_LABEL, Theme.TEXT_SECONDARY);
        row.add(lbl, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private JPanel makeCard() {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(0.8f));
                g2.draw(new RoundRectangle2D.Float(0.4f, 0.4f, getWidth()-0.8f, getHeight()-0.8f, 16, 16));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        return card;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Booking Confirmed ✅", JOptionPane.INFORMATION_MESSAGE);
    }
}
