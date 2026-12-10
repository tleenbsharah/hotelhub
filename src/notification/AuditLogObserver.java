package notification;

import java.util.Objects;

import audit.AuditLog;
import model.Booking;

public class AuditLogObserver implements BookingObserver {

    private final AuditLog log;

    public AuditLogObserver(AuditLog log) {
        this.log = Objects.requireNonNull(log);
    }

    @Override
    public void onEvent(BookingEvent event) {
        Booking b = event.getBooking();
        log.record("Booking #" + b.getId() + " " + event.getType().getLabel()
            + " | guest=" + b.getGuest().getName() + " | room=" + b.getRoom().getNumber()
            + " | status=" + b.getStatus()
            + (event.getDetail().isEmpty() ? "" : " | " + event.getDetail()));
    }
}
