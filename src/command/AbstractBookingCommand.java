package command;

import exception.UndoNotAllowedException;
import model.Booking;
import service.BookingLifecycleService;
import state.BookingState;

abstract class AbstractBookingCommand implements Command {

    protected final BookingLifecycleService lifecycle;

    AbstractBookingCommand(BookingLifecycleService lifecycle) {
        this.lifecycle = lifecycle;
    }

    /** Undo is only safe if nobody changed the booking after this command ran. */
    protected void ensureUnchanged(Booking booking, BookingState expected) {
        if (booking.getState() != expected) {
            throw new UndoNotAllowedException("Cannot undo: booking #" + booking.getId()
                + " has changed since (it is now " + booking.getStatus() + ")");
        }
    }
}
