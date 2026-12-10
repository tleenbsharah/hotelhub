package model;

import java.time.LocalDate;
import state.BookingState;
import state.BookingStatus;
import state.PendingState;

public class Booking {

    private final int id;
    private final Guest guest;
    private final Room room;
    private final DateRange dates;
    private final BookingExtras extras;
    private final Money totalPrice;
    private BookingState state;

    
    Booking(int id, Guest guest, Room room, DateRange dates,
            BookingExtras extras, Money totalPrice) {
        this.id = id;
        this.guest = guest;
        this.room = room;
        this.dates = dates;
        this.extras = extras;
        this.totalPrice = totalPrice;
        this.state = new PendingState();
    }

    public int getId() { return id; }
    public Guest getGuest() { return guest; }
    public Room getRoom() { return room; }
    public DateRange getDates() { return dates; }
    public BookingExtras getExtras() { return extras; }
    public Money getTotalPrice() { return totalPrice; }
    public BookingStatus getStatus() { return state.status(); }

    /** Snapshot of the current state (state objects are stateless, so it is safe to keep). Used by Command undo. */
    public BookingState getState() { return state; }

    /** Puts a previously taken snapshot back. Only the undo logic should call this. */
    public void restoreState(BookingState previous) { this.state = previous; }

    public void pay()                       { state = state.pay(); }
    public void checkIn(LocalDate today)    { state = state.checkIn(today, dates.getCheckIn()); }
    public void checkOut()                  { state = state.checkOut(); }
    public void cancel()                    { state = state.cancel(); }
    public void markNoShow(LocalDate today) { state = state.markNoShow(today, dates.getCheckIn()); }
}