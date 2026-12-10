package command;

import model.Booking;
import model.RoomStatus;
import service.BookingLifecycleService;
import state.BookingState;

public class CheckInCommand extends AbstractBookingCommand {

    private final int bookingId;
    private Booking booking;
    private BookingState before;
    private BookingState after;
    private RoomStatus roomBefore;

    public CheckInCommand(BookingLifecycleService lifecycle, int bookingId) {
        super(lifecycle);
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        Booking b = lifecycle.find(bookingId);
        BookingState stateBefore = b.getState();
        RoomStatus statusBefore = b.getRoom().getStatus();
        lifecycle.checkIn(bookingId);
        booking = b;
        before = stateBefore;
        roomBefore = statusBefore;
        after = b.getState();
    }

    @Override
    public void undo() {
        ensureUnchanged(booking, after);
        lifecycle.undoCheckIn(booking, before, roomBefore);
    }

    @Override
    public String describe() { return "Check in booking #" + bookingId; }
}
