package notification;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BookingEventPublisher {

    private final List<BookingObserver> observers = new ArrayList<>();

    public void subscribe(BookingObserver observer) {
        observers.add(Objects.requireNonNull(observer));
    }

    public void unsubscribe(BookingObserver observer) {
        observers.remove(observer);
    }

    public void publish(BookingEvent event) {
        for (BookingObserver observer : List.copyOf(observers)) {
            try {
                observer.onEvent(event);
            } catch (RuntimeException e) {
                // one broken listener (e.g. SMTP down) must never break the booking itself
                System.err.println("[Publisher] " + observer.getClass().getSimpleName()
                    + " failed: " + e.getMessage());
            }
        }
    }
}
