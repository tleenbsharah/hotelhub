package service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import exception.InvalidBookingException;
import exception.RoomNotAvailableException;
import model.Booking;
import model.BookingExtras;
import model.Guest;
import model.Money;
import model.Room;
import model.RoomStatus;
import notification.BookingEvent;
import notification.BookingEventPublisher;
import notification.BookingEventType;
import payment.PaymentResult;
import refund.RefundLedger;
import repository.BookingRepository;
import state.BookingState;

/**
 * Front door for everything that changes a booking: it delegates the rules to the
 * existing services / State classes, keeps the room status in step, and publishes
 * a BookingEvent so the Observers (email, SMS, housekeeping, audit) can react.
 */
public class BookingLifecycleService {

    private final BookingService bookingService;
    private final PaymentService payments;
    private final CancellationService cancellations;
    private final BookingRepository bookings;
    private final RefundLedger refunds;
    private final BookingEventPublisher publisher;
    private final Clock clock;

    public BookingLifecycleService(BookingService bookingService, PaymentService payments,
                                   CancellationService cancellations, BookingRepository bookings,
                                   RefundLedger refunds, BookingEventPublisher publisher,
                                   Clock clock) {
        this.bookingService = Objects.requireNonNull(bookingService);
        this.payments = Objects.requireNonNull(payments);
        this.cancellations = Objects.requireNonNull(cancellations);
        this.bookings = Objects.requireNonNull(bookings);
        this.refunds = Objects.requireNonNull(refunds);
        this.publisher = Objects.requireNonNull(publisher);
        this.clock = Objects.requireNonNull(clock);
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public Booking find(int bookingId) {
        return bookings.findById(bookingId).orElseThrow(
            () -> new InvalidBookingException("Booking " + bookingId + " not found"));
    }

    // ------------------------------------------------------------ forward actions

    public Booking createBooking(Guest guest, int roomNumber, LocalDate checkIn,
                                 LocalDate checkOut, BookingExtras extras) {
        Booking booking = bookingService.createBooking(guest, roomNumber, checkIn, checkOut, extras);
        publish(BookingEventType.CREATED, booking, "Total: " + booking.getTotalPrice() + " USD");
        return booking;
    }

    public PaymentResult pay(int bookingId) {
        Booking booking = find(bookingId);
        PaymentResult result = payments.pay(booking);   // declined -> PaymentException, booking stays PENDING
        publish(BookingEventType.CONFIRMED, booking,
            "Paid " + result.getAmount() + " USD via " + payments.getActiveProvider());
        return result;
    }

    public Money cancel(int bookingId) {
        Booking booking = find(bookingId);
        Money refund = cancellations.cancel(bookingId);
        if (refund.getAmount().signum() > 0) {
            refunds.record(bookingId, refund);
        }
        publish(BookingEventType.CANCELLED, booking, "Refund: " + refund + " USD");
        return refund;
    }

    public void checkIn(int bookingId) {
        Booking booking = find(bookingId);
        BookingState before = booking.getState();
        booking.checkIn(today());                       // State decides (status + date)
        Room room = booking.getRoom();
        if (room.getStatus() != RoomStatus.AVAILABLE) {
            booking.restoreState(before);               // keep the booking untouched
            throw new RoomNotAvailableException("Room " + room.getNumber() + " is "
                + room.getStatus() + " and cannot be checked into (it must be AVAILABLE)");
        }
        room.setStatus(RoomStatus.OCCUPIED);
        publish(BookingEventType.CHECKED_IN, booking, "");
    }

    public void checkOut(int bookingId) {
        Booking booking = find(bookingId);
        booking.checkOut();
        booking.getRoom().setStatus(RoomStatus.DIRTY);
        publish(BookingEventType.CHECKED_OUT, booking,
            "Room " + booking.getRoom().getNumber() + " is now DIRTY");
    }

    public void markNoShow(int bookingId) {
        Booking booking = find(bookingId);
        booking.markNoShow(today());
        publish(BookingEventType.NO_SHOW, booking, "No refund");
    }

    // ------------------------------------------------------------ reversals (used by Command.undo)

    public void undoCreate(Booking booking) {
        booking.cancel();                               // PENDING -> CANCELLED frees the room
        publish(BookingEventType.CREATION_UNDONE, booking, "");
    }

    public void redoCreate(Booking booking, BookingState pending) {
        ensureRoomStillFree(booking);
        booking.restoreState(pending);
        publish(BookingEventType.CREATED, booking, "Total: " + booking.getTotalPrice() + " USD");
    }

    public void undoCheckIn(Booking booking, BookingState before, RoomStatus roomBefore) {
        booking.restoreState(before);
        booking.getRoom().setStatus(roomBefore);
        publish(BookingEventType.CHECK_IN_UNDONE, booking, "");
    }

    public void undoCheckOut(Booking booking, BookingState before, RoomStatus roomBefore) {
        booking.restoreState(before);
        booking.getRoom().setStatus(roomBefore);
        publish(BookingEventType.CHECK_OUT_UNDONE, booking, "Housekeeping task removed");
    }

    public void undoCancel(Booking booking, BookingState before) {
        ensureRoomStillFree(booking);
        booking.restoreState(before);
        publish(BookingEventType.CANCELLATION_UNDONE, booking, "");
    }

    private void ensureRoomStillFree(Booking booking) {
        for (Booking other : bookings.findByRoom(booking.getRoom().getNumber())) {
            boolean holdsRoom = other != booking
                && other.getStatus() != state.BookingStatus.CANCELLED
                && other.getStatus() != state.BookingStatus.NO_SHOW;
            if (holdsRoom && other.getDates().overlaps(booking.getDates())) {
                throw new RoomNotAvailableException("Room " + booking.getRoom().getNumber()
                    + " is already booked for these dates");
            }
        }
    }

    private void publish(BookingEventType type, Booking booking, String detail) {
        publisher.publish(new BookingEvent(type, booking, LocalDateTime.now(clock), detail));
    }
}
