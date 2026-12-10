package ui;

import java.time.LocalDate;
import java.util.function.Supplier;

import app.HotelSystem;
import command.CancelBookingCommand;
import command.CheckInCommand;
import command.CheckOutCommand;
import command.CreateBookingCommand;
import exception.PaymentException;
import model.Booking;
import model.BookingExtras;
import model.Email;
import model.Guest;
import model.MembershipLevel;

/**
 * Runs every scenario of Appendix A of the project PDF and prints expected vs actual.
 * Each group of scenarios gets its own fresh HotelSystem (built by Main), with the hotel
 * date set by the scenario, so nothing depends on today's date.
 */
public class AcceptanceScenarios {

    private final Supplier<HotelSystem> factory;
    private int total;
    private int passed;

    public AcceptanceScenarios(Supplier<HotelSystem> factory) {
        this.factory = factory;
    }

    public void run() {
        total = 0;
        passed = 0;
        System.out.println("\n########## ACCEPTANCE SCENARIOS (Appendix A) ##########");

        pricing();
        payments();
        refunds();
        rooms();
        lifecycleAndUndo();

        System.out.println("\n########## RESULT: " + passed + " / " + total + " scenarios passed ##########");
    }

    // ------------------------------------------------------------------ Pricing

    private void pricing() {
        section("Pricing");

        check("P1", "REGULAR, Single, 3 nights, check-in 10 March, no extras", "174.00", () -> {
            HotelSystem s = fresh(d(2, 1));
            return s.lifecycle().createBooking(guest(MembershipLevel.REGULAR, null), 101,
                d(3, 10), d(3, 13), BookingExtras.none()).getTotalPrice().toString();
        });

        check("P2", "SILVER, Double, 2 nights, check-in 5 November, extra bed", "231.42", () ->
            p2Booking(fresh(d(10, 1))).getTotalPrice().toString());

        check("P3", "GOLD, Suite, 8 nights, check-in 1 July, airport pickup + late checkout", "1702.56", () -> {
            HotelSystem s = fresh(d(6, 1));
            return s.lifecycle().createBooking(guest(MembershipLevel.GOLD, null), 301,
                d(7, 1), d(7, 9), new BookingExtras(false, true, true, null)).getTotalPrice().toString();
        });

        check("P4", "Ramadan Offer active; REGULAR, Double, 3 nights, 15 February", "266.22", () -> {
            HotelSystem s = fresh(d(2, 1));
            s.pricing().setPolicy(s.pricingPolicies().get("RAMADAN"));
            return s.lifecycle().createBooking(guest(MembershipLevel.REGULAR, null), 201,
                d(2, 15), d(2, 18), BookingExtras.none()).getTotalPrice().toString();
        });

        check("P5", "P2 created under Standard, then manager switches to Ramadan; P2's total again",
            "231.42 (unchanged)", () -> {
                HotelSystem s = fresh(d(10, 1));
                Booking p2 = p2Booking(s);
                s.pricing().setPolicy(s.pricingPolicies().get("RAMADAN"));
                return p2.getTotalPrice() + " (unchanged)";
            });
    }

    // ------------------------------------------------------------------ Payments

    private void payments() {
        section("Payments");

        check("Y1", "Pay booking P1 with PayFast", "CONFIRMED", () -> {
            HotelSystem s = fresh(d(2, 1));
            Booking b = s.lifecycle().createBooking(guest(MembershipLevel.REGULAR, null), 101,
                d(3, 10), d(3, 13), BookingExtras.none());
            s.payments().switchProvider("PAYFAST");
            s.lifecycle().pay(b.getId());
            return b.getStatus().toString();
        });

        // Y2 and Y3 are one story: same booking, provider switched in between
        HotelSystem s = fresh(d(10, 1));
        Booking y2 = s.lifecycle().createBooking(guest(MembershipLevel.REGULAR, null), 301,
            d(11, 1), d(11, 21), BookingExtras.none());

        check("Y2", "REGULAR, Suite, 20 nights, check-in 1 Nov (total " + y2.getTotalPrice()
            + "); pay with GlobalPay", "Declined, booking PENDING*", () -> {
                s.payments().switchProvider("GLOBALPAY");
                try {
                    s.lifecycle().pay(y2.getId());
                    return "Payment accepted (unexpected), booking " + y2.getStatus();
                } catch (PaymentException e) {
                    return "Declined, booking " + y2.getStatus() + " (" + e.getMessage() + ")";
                }
            });

        check("Y3", "Manager switches provider to PayFast; pay the Y2 booking again", "CONFIRMED", () -> {
            s.payments().switchProvider("PAYFAST");
            s.lifecycle().pay(y2.getId());
            return y2.getStatus().toString();
        });
    }

    // ------------------------------------------------------------------ Refunds

    private void refunds() {
        section("Cancellations and refunds");

        check("R1", "P1 (paid, check-in 10 March) cancelled on 1 March (9 days before)", "174.00",
            () -> p1RefundOn(d(3, 1)));
        check("R2", "P1 cancelled on 6 March (4 days before)", "87.00", () -> p1RefundOn(d(3, 6)));
        check("R3", "P1 cancelled on 9 March (1 day before)", "0.00", () -> p1RefundOn(d(3, 9)));

        check("R4", "P3 (GOLD) cancelled 1 day before check-in", "1702.56", () -> {
            HotelSystem s = fresh(d(6, 1));
            Booking b = s.lifecycle().createBooking(guest(MembershipLevel.GOLD, null), 301,
                d(7, 1), d(7, 9), new BookingExtras(false, true, true, null));
            s.lifecycle().pay(b.getId());
            s.clock().setDate(d(6, 30));
            return s.lifecycle().cancel(b.getId()).toString();
        });

        check("R5", "A PENDING (unpaid) booking is cancelled", "Cancelled, refund 0.00", () -> {
            HotelSystem s = fresh(d(2, 1));
            Booking b = s.lifecycle().createBooking(guest(MembershipLevel.REGULAR, null), 101,
                d(3, 10), d(3, 13), BookingExtras.none());
            var refund = s.lifecycle().cancel(b.getId());
            return b.getStatus().toString().charAt(0) + b.getStatus().toString().substring(1).toLowerCase()
                + ", refund " + refund;
        });
    }

    // ------------------------------------------------------------------ Rooms

    private void rooms() {
        section("Rooms");

        check("L1", "Room 201 booked 10-13 March; new booking 12-14 March", "REJECTED*", () -> {
            HotelSystem s = fresh(d(2, 1));
            book201(s, d(3, 10), d(3, 13));
            book201(s, d(3, 12), d(3, 14));
            return "ACCEPTED";
        });

        check("L2", "Room 201 booked 10-13 March; new booking 13-15 March", "ACCEPTED", () -> {
            HotelSystem s = fresh(d(2, 1));
            book201(s, d(3, 10), d(3, 13));
            book201(s, d(3, 13), d(3, 15));
            return "ACCEPTED";
        });

        check("L3", "Book room 302 (MAINTENANCE in rooms.txt)", "REJECTED*", () -> {
            HotelSystem s = fresh(d(2, 1));
            s.lifecycle().createBooking(guest(MembershipLevel.REGULAR, null), 302,
                d(3, 10), d(3, 13), BookingExtras.none());
            return "ACCEPTED";
        });

        check("L4", "Check in a PENDING booking", "REJECTED*", () -> {
            HotelSystem s = fresh(d(3, 10));
            Booking b = s.lifecycle().createBooking(guest(MembershipLevel.REGULAR, null), 101,
                d(3, 10), d(3, 13), BookingExtras.none());
            s.lifecycle().checkIn(b.getId());
            return "ACCEPTED";
        });
    }

    // ------------------------------------------------------------------ Lifecycle, notifications, undo

    private void lifecycleAndUndo() {
        section("Lifecycle, notifications, housekeeping and undo");

        check("L5", "Full flow: book -> pay -> check in -> check out",
            "CHECKED_OUT; room DIRTY; 1 housekeeping task; 4 emails; 4 audit entries", () -> {
                HotelSystem s = fresh(d(3, 10));
                Booking b = fullFlow(s);
                return state(s, b) + "; " + s.email().sentCount() + " emails; " + auditEntries(s)
                    + " audit entries";
            });

        check("L6", "Housekeeping marks the room from L5 as cleaned", "room AVAILABLE; task completed=true", () -> {
            HotelSystem s = fresh(d(3, 10));
            Booking b = fullFlow(s);
            s.housekeeping().markCleaned(b.getRoom().getNumber());
            return "room " + b.getRoom().getStatus() + "; task completed="
                + s.housekeeping().allTasks().get(0).isCompleted();
        });

        check("L7", "Guest WITHOUT a phone confirms a booking", "emails=2, sms=0", () -> {
            HotelSystem s = fresh(d(2, 1));
            Booking b = s.lifecycle().createBooking(guest(MembershipLevel.REGULAR, null), 101,
                d(3, 10), d(3, 13), BookingExtras.none());
            s.lifecycle().pay(b.getId());
            return "emails=" + s.email().sentCount() + ", sms=" + s.sms().sentCount();
        });

        check("L7b", "(extra) Same, but the guest HAS a phone number", "emails=2, sms=2", () -> {
            HotelSystem s = fresh(d(2, 1));
            Booking b = s.lifecycle().createBooking(guest(MembershipLevel.REGULAR, "0599123456"), 101,
                d(3, 10), d(3, 13), BookingExtras.none());
            s.lifecycle().pay(b.getId());
            return "emails=" + s.email().sentCount() + ", sms=" + s.sms().sentCount();
        });

        check("L8", "Create a guest with email \"ahmad.mail.com\"", "REJECTED*", () -> {
            new Guest("Ahmad", new Email("ahmad.mail.com"), null, MembershipLevel.REGULAR);
            return "ACCEPTED";
        });

        // U1 and U2 continue from L5 (before cleaning)
        HotelSystem s = fresh(d(3, 10));
        Booking b = fullFlow(s);

        check("U1", "After L5 (before cleaning): undo the check-out",
            "CHECKED_IN; room OCCUPIED; 0 housekeeping tasks", () -> {
                s.history().undo();
                return state(s, b);
            });

        check("U2", "Redo after U1", "CHECKED_OUT; room DIRTY; 1 housekeeping task", () -> {
            s.history().redo();
            return state(s, b);
        });

        check("U3", "Cancel P1 on 1 March (refund 174.00 paid), then undo", "REJECTED*", () -> {
            HotelSystem u = fresh(d(2, 1));
            CreateBookingCommand create = new CreateBookingCommand(u.lifecycle(),
                guest(MembershipLevel.REGULAR, null), 101, d(3, 10), d(3, 13), BookingExtras.none());
            u.history().execute(create);
            Booking p1 = create.getBooking();
            u.lifecycle().pay(p1.getId());
            u.clock().setDate(d(3, 1));
            CancelBookingCommand cancel = new CancelBookingCommand(u.lifecycle(), p1.getId());
            u.history().execute(cancel);
            try {
                u.history().undo();
                return "ACCEPTED (unexpected)";
            } catch (RuntimeException e) {
                return "REJECTED: " + e.getMessage() + " [booking is still " + p1.getStatus()
                    + ", refund was " + cancel.getRefund() + "]";
            }
        });
    }

    // ------------------------------------------------------------------ helpers

    private Booking fullFlow(HotelSystem s) {
        CreateBookingCommand create = new CreateBookingCommand(s.lifecycle(),
            guest(MembershipLevel.REGULAR, null), 102, d(3, 10), d(3, 13), BookingExtras.none());
        s.history().execute(create);
        Booking b = create.getBooking();
        s.lifecycle().pay(b.getId());
        s.history().execute(new CheckInCommand(s.lifecycle(), b.getId()));
        s.history().execute(new CheckOutCommand(s.lifecycle(), b.getId()));
        return b;
    }

    private String state(HotelSystem s, Booking b) {
        int tasks = s.housekeeping().openTasks().size();
        return b.getStatus() + "; room " + b.getRoom().getStatus() + "; " + tasks
            + (tasks == 1 ? " housekeeping task" : " housekeeping tasks");
    }

    private long auditEntries(HotelSystem s) {
        return s.audit().entries().stream().filter(e -> e.contains("] Booking #")).count();
    }

    private Booking p2Booking(HotelSystem s) {
        return s.lifecycle().createBooking(guest(MembershipLevel.SILVER, null), 201,
            d(11, 5), d(11, 7), new BookingExtras(true, false, false, null));
    }

    private Booking book201(HotelSystem s, LocalDate in, LocalDate out) {
        return s.lifecycle().createBooking(guest(MembershipLevel.REGULAR, null), 201, in, out,
            BookingExtras.none());
    }

    private String p1RefundOn(LocalDate cancelDate) {
        HotelSystem s = fresh(d(2, 1));
        Booking b = s.lifecycle().createBooking(guest(MembershipLevel.REGULAR, null), 101,
            d(3, 10), d(3, 13), BookingExtras.none());
        s.lifecycle().pay(b.getId());
        s.clock().setDate(cancelDate);
        return s.lifecycle().cancel(b.getId()).toString();
    }

    private HotelSystem fresh(LocalDate today) {
        HotelSystem s = factory.get();
        s.clock().setDate(today);
        return s;
    }

    private Guest guest(MembershipLevel level, String phone) {
        return new Guest("Ahmad", new Email("ahmad@mail.com"), phone, level);
    }

    private LocalDate d(int month, int day) {
        return LocalDate.of(2027, month, day);
    }

    private void section(String name) {
        System.out.println("\n--- " + name + " ---");
    }

    private void check(String id, String description, String expected, Supplier<String> action) {
        String actual;
        try {
            actual = action.get();
        } catch (RuntimeException e) {
            actual = "REJECTED: " + e.getMessage();
        }
        boolean ok = expected.endsWith("*")
            ? actual.startsWith(expected.substring(0, expected.length() - 1))
            : actual.equals(expected);
        total++;
        if (ok) passed++;
        System.out.println("[" + (ok ? "PASS" : "FAIL") + "] " + id + "  " + description);
        System.out.println("         expected: " + expected);
        System.out.println("         actual  : " + actual);
    }
}
