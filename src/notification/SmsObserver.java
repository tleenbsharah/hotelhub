package notification;

import java.util.Objects;

import model.Booking;

public class SmsObserver implements BookingObserver {

    private final SmsSender sender;

    public SmsObserver(SmsSender sender) {
        this.sender = Objects.requireNonNull(sender);
    }

    @Override
    public void onEvent(BookingEvent event) {
        Booking b = event.getBooking();
        if (!event.getType().notifiesGuest() || !b.getGuest().hasPhone()) return;
        sender.send(b.getGuest().getPhone(),
            "HotelHub: booking #" + b.getId() + " " + event.getType().getLabel());
    }
}
