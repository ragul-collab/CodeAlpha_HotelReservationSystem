package com.hotel.service;

import com.hotel.model.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class FileService {
    private static final String DATA_DIR       = "data/";
    private static final String BOOKINGS_FILE  = DATA_DIR + "bookings.csv";
    private static final String GUESTS_FILE    = DATA_DIR + "guests.csv";

    public FileService() { new File(DATA_DIR).mkdirs(); }

    public void saveAll(HotelService hotel) {
        saveGuests(hotel);
        saveBookings(hotel);
    }

    private void saveGuests(HotelService hotel) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(GUESTS_FILE))) {
            pw.println("GUEST_ID,NAME,EMAIL,PHONE,ID_PROOF");
            for (Guest g : hotel.getAllGuests()) {
                pw.printf("%s,%s,%s,%s,%s%n",
                    g.getGuestId(), esc(g.getName()), esc(g.getEmail()), g.getPhone(), g.getIdProof());
            }
        } catch (IOException e) { System.err.println("Guest save error: " + e.getMessage()); }
    }

    private void saveBookings(HotelService hotel) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BOOKINGS_FILE))) {
            pw.println("BOOKING_ID,GUEST_ID,ROOM_NO,CHECK_IN,CHECK_OUT,STATUS,PAYMENT_METHOD,PAYMENT_STATUS,TOTAL,TAX,BOOKED_ON,GUESTS");
            for (Booking b : hotel.getAllBookings()) {
                pw.printf("%s,%s,%d,%s,%s,%s,%s,%s,%.2f,%.2f,%s,%d%n",
                    b.getBookingId(), b.getGuest().getGuestId(),
                    b.getRoom().getRoomNumber(),
                    b.getCheckIn(), b.getCheckOut(),
                    b.getStatus(), b.getPaymentMethod(), b.getPaymentStatus(),
                    b.getTotalAmount(), b.getTaxAmount(), b.getBookedOn(), b.getGuests());
            }
        } catch (IOException e) { System.err.println("Booking save error: " + e.getMessage()); }
    }

    public void loadAll(HotelService hotel) {
        Map<String, Guest> guestMap = loadGuests(hotel);
        loadBookings(hotel, guestMap);
    }

    private Map<String, Guest> loadGuests(HotelService hotel) {
        Map<String, Guest> map = new HashMap<>();
        File f = new File(GUESTS_FILE);
        if (!f.exists()) return map;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null && !line.isEmpty()) {
                String[] p = line.split(",", 5);
                if (p.length < 5) continue;
                Guest g = new Guest(p[0], p[1], p[2], p[3], p[4]);
                map.put(g.getGuestId(), g);
                hotel.addGuest(g);
            }
        } catch (Exception e) { System.err.println("Guest load error: " + e.getMessage()); }
        return map;
    }

    private void loadBookings(HotelService hotel, Map<String, Guest> guestMap) {
        File f = new File(BOOKINGS_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null && !line.isEmpty()) {
                String[] p = line.split(",");
                if (p.length < 12) continue;
                Guest guest = guestMap.get(p[1]);
                Room room   = hotel.getRooms().get(Integer.parseInt(p[2]));
                if (guest == null || room == null) continue;
                Booking b = new Booking(
                    p[0], guest, room,
                    LocalDate.parse(p[3]), LocalDate.parse(p[4]),
                    Booking.Status.valueOf(p[5]),
                    Booking.PaymentMethod.valueOf(p[6]),
                    Booking.PaymentStatus.valueOf(p[7]),
                    Double.parseDouble(p[8]), Double.parseDouble(p[9]),
                    p[10], Integer.parseInt(p[11])
                );
                hotel.addBooking(b);
                if (b.getStatus() == Booking.Status.CONFIRMED || b.getStatus() == Booking.Status.CHECKED_IN)
                    room.setStatus(Room.Status.BOOKED);
            }
        } catch (Exception e) { System.err.println("Booking load error: " + e.getMessage()); }
    }

    private String esc(String s) { return s == null ? "" : s.replace(",", ";"); }
}
