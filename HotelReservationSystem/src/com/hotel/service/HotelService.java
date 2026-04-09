package com.hotel.service;

import com.hotel.model.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class HotelService {
    private Map<Integer, Room> rooms;
    private List<Booking> bookings;
    private List<Guest> guests;

    public HotelService() {
        rooms    = new LinkedHashMap<>();
        bookings = new ArrayList<>();
        guests   = new ArrayList<>();
        initRooms();
    }

    private void initRooms() {
        // Floor 1 — Standard
        rooms.put(101, new Room(101, Room.Category.STANDARD, 2500, 2, "WiFi, TV, AC, Breakfast"));
        rooms.put(102, new Room(102, Room.Category.STANDARD, 2500, 2, "WiFi, TV, AC, Breakfast"));
        rooms.put(103, new Room(103, Room.Category.STANDARD, 2800, 3, "WiFi, TV, AC, Breakfast, Sea View"));
        rooms.put(104, new Room(104, Room.Category.STANDARD, 2500, 2, "WiFi, TV, AC, Breakfast"));
        rooms.put(105, new Room(105, Room.Category.STANDARD, 2500, 2, "WiFi, TV, AC, Breakfast"));

        // Floor 2 — Deluxe
        rooms.put(201, new Room(201, Room.Category.DELUXE, 4500, 2, "WiFi, Smart TV, AC, Mini Bar, Breakfast, Gym"));
        rooms.put(202, new Room(202, Room.Category.DELUXE, 4500, 2, "WiFi, Smart TV, AC, Mini Bar, Breakfast, Gym"));
        rooms.put(203, new Room(203, Room.Category.DELUXE, 5000, 3, "WiFi, Smart TV, AC, Mini Bar, Sea View, Balcony"));
        rooms.put(204, new Room(204, Room.Category.DELUXE, 4500, 2, "WiFi, Smart TV, AC, Mini Bar, Breakfast, Gym"));
        rooms.put(205, new Room(205, Room.Category.DELUXE, 5000, 4, "WiFi, Smart TV, AC, Mini Bar, Sea View, Balcony"));

        // Floor 3 — Suite
        rooms.put(301, new Room(301, Room.Category.SUITE, 9500, 2,  "WiFi, Smart TV, Jacuzzi, Butler, Sea View, Balcony, Lounge"));
        rooms.put(302, new Room(302, Room.Category.SUITE, 9500, 2,  "WiFi, Smart TV, Jacuzzi, Butler, Sea View, Balcony, Lounge"));
        rooms.put(303, new Room(303, Room.Category.SUITE, 12000, 4, "Presidential Suite, All Amenities, Private Pool, Butler"));
        rooms.put(304, new Room(304, Room.Category.SUITE, 9500, 2,  "WiFi, Smart TV, Jacuzzi, Butler, Sea View, Balcony, Lounge"));
    }

    // ── Search available rooms ──
    public List<Room> searchAvailableRooms(Room.Category category, LocalDate checkIn,
                                            LocalDate checkOut, int guests) {
        return rooms.values().stream()
            .filter(r -> category == null || r.getCategory() == category)
            .filter(r -> r.getCapacity() >= guests)
            .filter(r -> isRoomAvailable(r.getRoomNumber(), checkIn, checkOut))
            .collect(Collectors.toList());
    }

    public boolean isRoomAvailable(int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        return bookings.stream()
            .filter(b -> b.getRoom().getRoomNumber() == roomNumber)
            .filter(b -> b.getStatus() != Booking.Status.CANCELLED)
            .noneMatch(b -> checkIn.isBefore(b.getCheckOut()) && checkOut.isAfter(b.getCheckIn()));
    }

    // ── Create booking ──
    public Booking createBooking(Guest guest, int roomNumber, LocalDate checkIn,
                                  LocalDate checkOut, Booking.PaymentMethod paymentMethod, int numGuests) {
        Room room = rooms.get(roomNumber);
        if (room == null || !isRoomAvailable(roomNumber, checkIn, checkOut)) return null;

        guests.add(guest);
        Booking booking = new Booking(guest, room, checkIn, checkOut, paymentMethod, numGuests);
        bookings.add(booking);
        room.setStatus(Room.Status.BOOKED);
        return booking;
    }

    // ── Cancel booking ──
    public boolean cancelBooking(String bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId().equals(bookingId) && b.getStatus() == Booking.Status.CONFIRMED) {
                b.setStatus(Booking.Status.CANCELLED);
                b.setPaymentStatus(Booking.PaymentStatus.REFUNDED);
                // Free up room if no other active bookings
                boolean stillBooked = bookings.stream()
                    .filter(x -> x.getRoom().getRoomNumber() == b.getRoom().getRoomNumber())
                    .anyMatch(x -> x.getStatus() == Booking.Status.CONFIRMED
                                || x.getStatus() == Booking.Status.CHECKED_IN);
                if (!stillBooked) b.getRoom().setStatus(Room.Status.AVAILABLE);
                return true;
            }
        }
        return false;
    }

    // ── Check in ──
    public boolean checkIn(String bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId().equals(bookingId) && b.getStatus() == Booking.Status.CONFIRMED) {
                b.setStatus(Booking.Status.CHECKED_IN);
                return true;
            }
        }
        return false;
    }

    // ── Check out ──
    public boolean checkOut(String bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId().equals(bookingId) && b.getStatus() == Booking.Status.CHECKED_IN) {
                b.setStatus(Booking.Status.CHECKED_OUT);
                b.getRoom().setStatus(Room.Status.AVAILABLE);
                return true;
            }
        }
        return false;
    }

    // ── Stats ──
    public long getTotalRooms()      { return rooms.size(); }
    public long getAvailableRooms()  { return rooms.values().stream().filter(Room::isAvailable).count(); }
    public long getBookedRooms()     { return bookings.stream().filter(b -> b.getStatus() == Booking.Status.CONFIRMED || b.getStatus() == Booking.Status.CHECKED_IN).count(); }
    public double getTotalRevenue()  { return bookings.stream().filter(b -> b.getStatus() != Booking.Status.CANCELLED).mapToDouble(Booking::getTotalAmount).sum(); }

    public Map<Integer, Room>  getAllRooms()    { return rooms; }
    public List<Booking>       getAllBookings() { return bookings; }
    public List<Guest>         getAllGuests()   { return guests; }

    public Booking findBooking(String id) {
        return bookings.stream().filter(b -> b.getBookingId().equals(id)).findFirst().orElse(null);
    }

    public void addBooking(Booking b)  { bookings.add(b); }
    public void addGuest(Guest g)      { guests.add(g); }
    public Map<Integer, Room> getRooms() { return rooms; }
}
