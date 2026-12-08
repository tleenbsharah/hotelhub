package test;

import java.time.LocalDate;
import java.util.Map;
import java.util.function.Supplier;

import com.thirdparty.PayFastClient;
import factory.DoubleRoomFactory;
import factory.RoomLoader;
import factory.SingleRoomFactory;
import factory.SuiteRoomFactory;
import model.Booking;
import model.BookingExtras;
import model.Email;
import model.Guest;
import model.MembershipLevel;
import model.Room;
import payment.PayFastAdapter;
import pricing.PricingService;
import pricing.StandardPricingPolicy;
import repository.InMemoryBookingRepository;
import repository.InMemoryRoomRepository;
import repository.RoomRepository;
import service.BookingService;
import service.PaymentService;

public class BookingStateTest {

    public static void main(String[] args) throws Exception {

        RoomRepository rooms = new InMemoryRoomRepository();
        RoomLoader loader = new RoomLoader(Map.of(
            "SINGLE", new SingleRoomFactory(),
            "DOUBLE", new DoubleRoomFactory(),
            "SUITE", new SuiteRoomFactory()));
        for (Room r : loader.loadRooms("rooms.txt")) {
            rooms.save(r);
        }

        BookingService bookings = new BookingService(
            new InMemoryBookingRepository(), rooms,
            new PricingService(new StandardPricingPolicy()));
        PaymentService payments = new PaymentService(
            Map.of("PAYFAST", new PayFastAdapter(new PayFastClient(), "pf-key", "USD")),
            "PAYFAST");

        Guest guest = new Guest("Ahmad", new Email("ahmad@mail.com"),
            null, MembershipLevel.REGULAR);
        LocalDate in = LocalDate.of(2027, 3, 10);
        LocalDate out = LocalDate.of(2027, 3, 13);

        Booking a = bookings.createBooking(guest, 101, in, out, BookingExtras.none());
        run("L4 expected REJECTED (check-in on PENDING)", () -> { a.checkIn(in); return a.getStatus(); });

        payments.pay(a);
        run("expected REJECTED (check-in before the date)", () -> { a.checkIn(in.minusDays(1)); return a.getStatus(); });
        run("expected CHECKED_IN", () -> { a.checkIn(in); return a.getStatus(); });
        run("expected CHECKED_OUT", () -> { a.checkOut(); return a.getStatus(); });
        run("expected REJECTED (cancel after check-out)", () -> { a.cancel(); return a.getStatus(); });

        Booking b = bookings.createBooking(guest, 102, in, out, BookingExtras.none());
        payments.pay(b);
        run("expected REJECTED (no-show before the date)", () -> { b.markNoShow(in.minusDays(1)); return b.getStatus(); });
        run("expected NO_SHOW", () -> { b.markNoShow(in); return b.getStatus(); });
    }

    private static void run(String label, Supplier<Object> action) {
        try {
            System.out.println(label + "  ->  actual: " + action.get());
        } catch (RuntimeException e) {
            System.out.println(label + "  ->  actual: REJECTED (" + e.getMessage() + ")");
        }
    }
}