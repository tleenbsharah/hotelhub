package command;

import exception.UndoNotAllowedException;
import model.Booking;
import model.Money;
import service.BookingLifecycleService;
import state.BookingState;

public class CancelBookingCommand extends AbstractBookingCommand {

    private final int bookingId;
    private Booking booking;
    private BookingState before;
    private BookingState after;
    private Money refund;

    public CancelBookingCommand(BookingLifecycleService lifecycle, int bookingId) {
        super(lifecycle);
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        Booking b = lifecycle.find(bookingId);
        BookingState stateBefore = b.getState();
        Money paidBack = lifecycle.cancel(bookingId);
        booking = b;
        before = stateBefore;
        after = b.getState();
        refund = paidBack;
    }

    @Override
    public void undo() {
        if (refund.getAmount().signum() > 0) {
            throw new UndoNotAllowedException("Cannot undo: the refund of " + refund
                + " USD for booking #" + bookingId
                + " has already been paid back to the guest");
        }
        ensureUnchanged(booking, after);
        try {
            lifecycle.undoCancel(booking, before);
        } catch (exception.RoomNotAvailableException e) {
            throw new UndoNotAllowedException("Cannot undo: " + e.getMessage());
        }
    }

    public Money getRefund() { return refund; }

    @Override
    public String describe() { return "Cancel booking #" + bookingId; }
}
