package command;

import exception.UndoNotAllowedException;
import model.Booking;
import model.RoomStatus;
import service.BookingLifecycleService;
import state.BookingState;

public class CheckOutCommand extends AbstractBookingCommand {

    private final int bookingId;
    private Booking booking;
    private BookingState before;
    private BookingState after;
    private RoomStatus roomBefore;
    private RoomStatus roomAfter;

    public CheckOutCommand(BookingLifecycleService lifecycle, int bookingId) {
        super(lifecycle);
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        Booking b = lifecycle.find(bookingId);
        BookingState stateBefore = b.getState();
        RoomStatus statusBefore = b.getRoom().getStatus();
        lifecycle.checkOut(bookingId);
        booking = b;
        before = stateBefore;
        roomBefore = statusBefore;
        after = b.getState();
        roomAfter = b.getRoom().getStatus();
    }

    @Override
    public void undo() {
        ensureUnchanged(booking, after);
        if (booking.getRoom().getStatus() != roomAfter) {
            throw new UndoNotAllowedException("Cannot undo: room " + booking.getRoom().getNumber()
                + " is now " + booking.getRoom().getStatus()
                + " (it was already cleaned or reused after the check-out)");
        }
        lifecycle.undoCheckOut(booking, before, roomBefore);
    }

    @Override
    public String describe() { return "Check out booking #" + bookingId; }
}
