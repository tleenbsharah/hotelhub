package command;

import java.time.LocalDate;

import model.Booking;
import model.BookingExtras;
import model.Guest;
import service.BookingLifecycleService;
import state.BookingState;

public class CreateBookingCommand extends AbstractBookingCommand {

    private final Guest guest;
    private final int roomNumber;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final BookingExtras extras;

    private Booking booking;
    private BookingState pendingState;

    public CreateBookingCommand(BookingLifecycleService lifecycle, Guest guest, int roomNumber,
                                LocalDate checkIn, LocalDate checkOut, BookingExtras extras) {
        super(lifecycle);
        this.guest = guest;
        this.roomNumber = roomNumber;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.extras = extras;
    }

    @Override
    public void execute() {
        if (booking == null) {
            booking = lifecycle.createBooking(guest, roomNumber, checkIn, checkOut, extras);
            pendingState = booking.getState();
        } else {
            // redo: bring the SAME booking back (later commands in the history refer to it)
            lifecycle.redoCreate(booking, pendingState);
        }
    }

    @Override
    public void undo() {
        ensureUnchanged(booking, pendingState);          // e.g. already paid -> refused
        lifecycle.undoCreate(booking);
    }

    public Booking getBooking() { return booking; }

    @Override
    public String describe() {
        return "Create booking" + (booking == null ? "" : " #" + booking.getId())
            + " (room " + roomNumber + ", " + checkIn + " to " + checkOut + ")";
    }
}
