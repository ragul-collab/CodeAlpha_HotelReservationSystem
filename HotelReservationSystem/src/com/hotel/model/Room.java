package com.hotel.model;

public class Room {
    public enum Category { STANDARD, DELUXE, SUITE }
    public enum Status { AVAILABLE, BOOKED, MAINTENANCE }

    private int roomNumber;
    private Category category;
    private Status status;
    private double pricePerNight;
    private int capacity;
    private String amenities;
    private String floor;

    public Room(int roomNumber, Category category, double pricePerNight, int capacity, String amenities) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.capacity = capacity;
        this.amenities = amenities;
        this.status = Status.AVAILABLE;
        this.floor = String.valueOf(roomNumber / 100);
    }

    public int getRoomNumber() { return roomNumber; }
    public Category getCategory() { return category; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public double getPricePerNight() { return pricePerNight; }
    public int getCapacity() { return capacity; }
    public String getAmenities() { return amenities; }
    public String getFloor() { return floor; }
    public boolean isAvailable() { return status == Status.AVAILABLE; }

    public String getCategoryIcon() {
        return switch (category) {
            case STANDARD -> "🛏";
            case DELUXE   -> "🌟";
            case SUITE    -> "👑";
        };
    }

    public String getCategoryColor() {
        return switch (category) {
            case STANDARD -> "#4A90D9";
            case DELUXE   -> "#9B59B6";
            case SUITE    -> "#F39C12";
        };
    }
}
