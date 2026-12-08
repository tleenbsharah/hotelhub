package state;

public class CheckedOutState extends AbstractBookingState {
    @Override public BookingStatus status() { return BookingStatus.CHECKED_OUT; }
}