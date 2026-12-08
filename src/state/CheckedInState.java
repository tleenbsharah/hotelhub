package state;

public class CheckedInState extends AbstractBookingState {
    @Override public BookingStatus status() { return BookingStatus.CHECKED_IN; }
    @Override public BookingState checkOut() { return new CheckedOutState(); }
}