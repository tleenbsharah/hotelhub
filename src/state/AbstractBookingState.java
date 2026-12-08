package state;

import java.time.LocalDate;
import exception.InvalidStateTransitionException;

public abstract class AbstractBookingState implements BookingState {

    @Override public BookingState pay() { throw reject("pay"); }
    @Override public BookingState checkIn(LocalDate today, LocalDate checkInDate) { throw reject("check in"); }
    @Override public BookingState checkOut() { throw reject("check out"); }
    @Override public BookingState cancel() { throw reject("cancel"); }
    @Override public BookingState markNoShow(LocalDate today, LocalDate checkInDate) { throw reject("mark as no-show"); }

    protected InvalidStateTransitionException reject(String action) {
        return new InvalidStateTransitionException(
            "Cannot " + action + " a booking that is " + status());
    }
}