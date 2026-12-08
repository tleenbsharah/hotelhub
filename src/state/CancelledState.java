package state;

public class CancelledState extends AbstractBookingState {
    @Override public BookingStatus status() { return BookingStatus.CANCELLED; }
}