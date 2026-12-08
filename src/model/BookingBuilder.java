package model;

import java.time.LocalDate;
import exception.InvalidBookingException;

public class BookingBuilder {

    private int id;
    private Guest guest;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Money totalPrice;
    private boolean extraBed;
    private boolean airportPickup;
    private boolean lateCheckout;
    private String specialRequests;

    public BookingBuilder id(int id) { this.id = id; return this; }
    public BookingBuilder guest(Guest guest) { this.guest = guest; return this; }
    public BookingBuilder room(Room room) { this.room = room; return this; }
    public BookingBuilder checkIn(LocalDate checkIn) { this.checkIn = checkIn; return this; }
    public BookingBuilder checkOut(LocalDate checkOut) { this.checkOut = checkOut; return this; }
    public BookingBuilder totalPrice(Money totalPrice) { this.totalPrice = totalPrice; return this; }
    public BookingBuilder extraBed(boolean value) { this.extraBed = value; return this; }
    public BookingBuilder airportPickup(boolean value) { this.airportPickup = value; return this; }
    public BookingBuilder lateCheckout(boolean value) { this.lateCheckout = value; return this; }
    public BookingBuilder specialRequests(String text) { this.specialRequests = text; return this; }

    public Booking build() {
        if (guest == null) throw new InvalidBookingException("Guest is required");
        if (room == null) throw new InvalidBookingException("Room is required");
        if (totalPrice == null) throw new InvalidBookingException("Total price is required");

        DateRange dates;
        try {
            dates = new DateRange(checkIn, checkOut);
        } catch (IllegalArgumentException e) {
            throw new InvalidBookingException(e.getMessage());
        }

        BookingExtras extras =
            new BookingExtras(extraBed, airportPickup, lateCheckout, specialRequests);

        return new Booking(id, guest, room, dates, extras, totalPrice);
    }
}