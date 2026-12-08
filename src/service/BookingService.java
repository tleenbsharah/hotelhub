package service;

import java.time.LocalDate;
import java.util.Objects;

import exception.InvalidBookingException;
import exception.RoomNotAvailableException;
import model.Booking;
import model.BookingBuilder;
import model.BookingExtras;
import model.DateRange;
import model.Guest;
import model.Money;
import model.Room;
import pricing.AirportPickupDecorator;
import pricing.BasePriceCalculator;
import pricing.ExtraBedDecorator;
import pricing.LateCheckoutDecorator;
import pricing.PriceCalculator;
import pricing.PricingService;
import repository.BookingRepository;
import repository.RoomRepository;
import state.BookingStatus;

public class BookingService {

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final PricingService pricing;

    public BookingService(BookingRepository bookings,
                          RoomRepository rooms,
                          PricingService pricing) {
        this.bookings = Objects.requireNonNull(bookings);
        this.rooms = Objects.requireNonNull(rooms);
        this.pricing = Objects.requireNonNull(pricing);
    }

    public Booking createBooking(Guest guest, int roomNumber,
                                 LocalDate checkIn, LocalDate checkOut,
                                 BookingExtras extras) {

        Room room = rooms.findByNumber(roomNumber)          // adjust to RoomRepository
            .orElseThrow(() -> new InvalidBookingException(
                "Room " + roomNumber + " does not exist"));

        if (!room.isBookable()) {
            throw new RoomNotAvailableException(
                "Room " + roomNumber + " is under maintenance");
        }

        DateRange dates = toDateRange(checkIn, checkOut);
        ensureNoOverlap(roomNumber, dates);

        Money total = pricing.calculateTotal(
            buildCalculator(room, extras), guest, dates);

        Booking booking = new BookingBuilder()
            .id(bookings.nextId())
            .guest(guest)
            .room(room)
            .checkIn(checkIn)
            .checkOut(checkOut)
            .totalPrice(total)
            .extraBed(extras.hasExtraBed())
            .airportPickup(extras.hasAirportPickup())
            .lateCheckout(extras.hasLateCheckout())
            .specialRequests(extras.getSpecialRequests())
            .build();

        bookings.save(booking);
        return booking;
    }

    private DateRange toDateRange(LocalDate checkIn, LocalDate checkOut) {
        try {
            return new DateRange(checkIn, checkOut);
        } catch (IllegalArgumentException e) {
            throw new InvalidBookingException(e.getMessage());
        }
    }

    private void ensureNoOverlap(int roomNumber, DateRange dates) {
        for (Booking existing : bookings.findByRoom(roomNumber)) {
            BookingStatus status = existing.getStatus();
            boolean stillHoldsRoom =
                status != BookingStatus.CANCELLED && status != BookingStatus.NO_SHOW;
            if (stillHoldsRoom && existing.getDates().overlaps(dates)) {
                throw new RoomNotAvailableException(
                    "Room " + roomNumber + " is already booked for these dates");
            }
        }
    }

    private PriceCalculator buildCalculator(Room room, BookingExtras extras) {
        PriceCalculator calc = new BasePriceCalculator(room);      // adjust constructor
        if (extras.hasExtraBed())      calc = new ExtraBedDecorator(calc);
        if (extras.hasAirportPickup()) calc = new AirportPickupDecorator(calc);
        if (extras.hasLateCheckout())  calc = new LateCheckoutDecorator(calc);
        return calc;
    }
}