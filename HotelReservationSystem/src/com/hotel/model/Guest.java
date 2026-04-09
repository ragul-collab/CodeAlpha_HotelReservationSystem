package com.hotel.model;

public class Guest {
    private String guestId;
    private String name;
    private String email;
    private String phone;
    private String idProof;

    private static int counter = 1;

    public Guest(String name, String email, String phone, String idProof) {
        this.guestId  = String.format("GST%04d", counter++);
        this.name     = name;
        this.email    = email;
        this.phone    = phone;
        this.idProof  = idProof;
    }

    public Guest(String guestId, String name, String email, String phone, String idProof) {
        this.guestId  = guestId;
        this.name     = name;
        this.email    = email;
        this.phone    = phone;
        this.idProof  = idProof;
    }

    public String getGuestId()  { return guestId; }
    public String getName()     { return name; }
    public String getEmail()    { return email; }
    public String getPhone()    { return phone; }
    public String getIdProof()  { return idProof; }
}
