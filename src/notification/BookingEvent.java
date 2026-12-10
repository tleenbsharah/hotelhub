package notification;

import java.time.LocalDateTime;
import java.util.Objects;

import model.Booking;

public final class BookingEvent {

    private final BookingEventType type;
    private final Booking booking;
    private final LocalDateTime timestamp;
    private final String detail;

    public BookingEvent(BookingEventType type, Booking booking,
                        LocalDateTime timestamp, String detail) {
        this.type = Objects.requireNonNull(type);
        this.booking = Objects.requireNonNull(booking);
        this.timestamp = Objects.requireNonNull(timestamp);
        this.detail = detail == null ? "" : detail;
    }

    public BookingEventType getType() { return type; }
    public Booking getBooking() { return booking; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDetail() { return detail; }
}
