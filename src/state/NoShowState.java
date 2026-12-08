package state;

public class NoShowState extends AbstractBookingState {
    @Override public BookingStatus status() { return BookingStatus.NO_SHOW; }
}