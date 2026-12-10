package notification;

import java.util.Objects;

import model.Booking;

public class EmailObserver implements BookingObserver {

    private final EmailSender sender;

    public EmailObserver(EmailSender sender) {
        this.sender = Objects.requireNonNull(sender);
    }

    @Override
    public void onEvent(BookingEvent event) {
        if (!event.getType().notifiesGuest()) return;
        Booking b = event.getBooking();
        sender.send(b.getGuest().getEmail().getValue(),
            "Booking #" + b.getId() + " " + event.getType().getLabel(),
            "Dear " + b.getGuest().getName() + ", your booking #" + b.getId()
                + " for room " + b.getRoom().getNumber() + " was "
                + event.getType().getLabel() + ". " + event.getDetail());
    }
}
