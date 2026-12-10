package notification;

import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import housekeeping.HousekeepingService;
import model.Booking;

/** Informs housekeeping. Reactions are a lookup table, so there is no if/switch on the event type. */
public class HousekeepingObserver implements BookingObserver {

    private final Map<BookingEventType, Consumer<Booking>> reactions;

    public HousekeepingObserver(HousekeepingService housekeeping) {
        Objects.requireNonNull(housekeeping);
        this.reactions = Map.of(
            BookingEventType.CHECKED_OUT, housekeeping::createTaskFor,
            BookingEventType.CHECK_OUT_UNDONE, b -> housekeeping.removeTaskFor(b.getId()));
    }

    @Override
    public void onEvent(BookingEvent event) {
        reactions.getOrDefault(event.getType(), b -> { }).accept(event.getBooking());
    }
}
