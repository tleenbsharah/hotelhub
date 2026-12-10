package ui;

import app.HotelSystem;
import command.CancelBookingCommand;
import command.CheckInCommand;
import command.CheckOutCommand;
import command.CreateBookingCommand;
import model.Booking;
import model.BookingExtras;
import model.Email;
import model.Guest;
import model.MembershipLevel;
import model.Money;
import model.Room;
import payment.PaymentResult;

public class ReceptionistMenu extends Menu {

    private final HotelSystem hotel;

    public ReceptionistMenu(Prompter in, HotelSystem hotel) {
        super(in, "RECEPTIONIST");
        this.hotel = hotel;
        add("Create booking", this::createBooking);
        add("Pay booking", this::pay);
        add("Check in", this::checkIn);
        add("Check out", this::checkOut);
        add("Cancel booking", this::cancel);
        add("Mark booking as NO_SHOW", this::noShow);
        add("Undo last action", this::undo);
        add("Redo", this::redo);
        add("List rooms", this::listRooms);
        add("List bookings", this::listBookings);
    }

    private void createBooking() {
        String name = in.ask("Guest name");
        Email email = new Email(in.ask("Email"));
        String phone = in.ask("Phone (optional, Enter to skip)");
        MembershipLevel level = parseMembership(in.ask("Membership (REGULAR/SILVER/GOLD)"));
        Guest guest = new Guest(name, email, phone.isBlank() ? null : phone, level);

        int roomNumber = in.askInt("Room number");
        var checkIn = in.askDate("Check-in");
        var checkOut = in.askDate("Check-out");
        boolean bed = in.askYesNo("Extra bed?");
        boolean pickup = in.askYesNo("Airport pickup?");
        boolean late = in.askYesNo("Late checkout?");
        String requests = in.ask("Special requests (optional)");

        CreateBookingCommand command = new CreateBookingCommand(hotel.lifecycle(), guest, roomNumber,
            checkIn, checkOut, new BookingExtras(bed, pickup, late, requests.isBlank() ? null : requests));
        hotel.history().execute(command);
        Booking b = command.getBooking();
        in.say("Booking #" + b.getId() + " created: total " + b.getTotalPrice()
            + " USD, status " + b.getStatus());
    }

    private void pay() {
        int id = in.askInt("Booking id");
        PaymentResult result = hotel.lifecycle().pay(id);
        in.say("Payment OK via " + hotel.payments().getActiveProvider()
            + " (transaction " + result.getTransactionId() + "). Booking is now "
            + hotel.lifecycle().find(id).getStatus());
    }

    private void checkIn() {
        int id = in.askInt("Booking id");
        hotel.history().execute(new CheckInCommand(hotel.lifecycle(), id));
        in.say("Booking #" + id + " is now " + hotel.lifecycle().find(id).getStatus());
    }

    private void checkOut() {
        int id = in.askInt("Booking id");
        hotel.history().execute(new CheckOutCommand(hotel.lifecycle(), id));
        in.say("Booking #" + id + " is now " + hotel.lifecycle().find(id).getStatus()
            + "; room " + hotel.lifecycle().find(id).getRoom().getNumber()
            + " is " + hotel.lifecycle().find(id).getRoom().getStatus());
    }

    private void cancel() {
        int id = in.askInt("Booking id");
        CancelBookingCommand command = new CancelBookingCommand(hotel.lifecycle(), id);
        hotel.history().execute(command);
        Money refund = command.getRefund();
        in.say("Booking #" + id + " cancelled. Refund: " + refund + " USD");
    }

    private void noShow() {
        int id = in.askInt("Booking id");
        hotel.lifecycle().markNoShow(id);
        in.say("Booking #" + id + " is now " + hotel.lifecycle().find(id).getStatus());
    }

    private void undo() {
        in.say("Undone: " + hotel.history().undo());
    }

    private void redo() {
        in.say("Redone: " + hotel.history().redo());
    }

    private void listRooms() {
        for (Room r : hotel.rooms().findAll()) {
            in.say(" Room " + r.getNumber() + "  " + r.getType() + "  " + r.getStatus());
        }
    }

    private void listBookings() {
        if (hotel.bookings().findAll().isEmpty()) {
            in.say(" (no bookings)");
        }
        for (Booking b : hotel.bookings().findAll()) {
            in.say(" #" + b.getId() + "  " + b.getGuest().getName() + "  room "
                + b.getRoom().getNumber() + "  " + b.getDates().getCheckIn() + " -> "
                + b.getDates().getCheckOut() + "  " + b.getTotalPrice() + " USD  " + b.getStatus());
        }
    }

    private MembershipLevel parseMembership(String text) {
        try {
            return MembershipLevel.valueOf(text.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Membership must be REGULAR, SILVER or GOLD");
        }
    }
}
