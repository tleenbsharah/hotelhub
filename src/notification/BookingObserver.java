package notification;

public interface BookingObserver {
    void onEvent(BookingEvent event);
}
