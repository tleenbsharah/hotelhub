package state;

import java.time.LocalDate;
import exception.InvalidStateTransitionException;

public class ConfirmedState extends AbstractBookingState {
    @Override public BookingStatus status() { return BookingStatus.CONFIRMED; }

    @Override
    public BookingState checkIn(LocalDate today, LocalDate checkInDate) {
        if (!today.equals(checkInDate)) {
            throw new InvalidStateTransitionException(
                "Check-in is only possible on the check-in date (" + checkInDate + ")");
        }
        return new CheckedInState();
    }

    @Override public BookingState cancel() { return new CancelledState(); }

    @Override
    public BookingState markNoShow(LocalDate today, LocalDate checkInDate) {
        if (today.isBefore(checkInDate)) {
            throw new InvalidStateTransitionException(
                "No-show can only be marked on or after the check-in date (" + checkInDate + ")");
        }
        return new NoShowState();
    }
}