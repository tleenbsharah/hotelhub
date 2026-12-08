package test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;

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
import refund.GoldRefundPolicy;
import refund.RefundPolicySelector;
import refund.StandardRefundPolicy;
import repository.BookingRepository;
import repository.InMemoryBookingRepository;
import repository.InMemoryRoomRepository;
import repository.RoomRepository;
import service.BookingService;
import service.CancellationService;
import service.PaymentService;

public class RefundTest {

    public static void main(String[] args) throws Exception {

        RoomRepository rooms = new InMemoryRoomRepository();
        RoomLoader loader = new RoomLoader(Map.of(
            "SINGLE", new SingleRoomFactory(),
            "DOUBLE", new DoubleRoomFactory(),
            "SUITE", new SuiteRoomFactory()));
        for (Room r : loader.loadRooms("rooms.txt")) {
            rooms.save(r);
        }

        BookingRepository bookings = new InMemoryBookingRepository();
        BookingService bookingService = new BookingService(
            bookings, rooms, new PricingService(new StandardPricingPolicy()));
        PaymentService payments = new PaymentService(
            Map.of("PAYFAST", new PayFastAdapter(new PayFastClient(), "pf-key", "USD")),
            "PAYFAST");
        RefundPolicySelector selector = new RefundPolicySelector(
            new StandardRefundPolicy(), Map.of(MembershipLevel.GOLD, new GoldRefundPolicy()));

        Guest regular = new Guest("Ahmad", new Email("ahmad@mail.com"),
            null, MembershipLevel.REGULAR);
        Guest gold = new Guest("Lina", new Email("lina@mail.com"),
            null, MembershipLevel.GOLD);

        LocalDate marchIn = LocalDate.of(2027, 3, 10);
        LocalDate marchOut = LocalDate.of(2027, 3, 13);

        // R1, R2, R3: same kind of booking as P1, each in its own room
        for (Object[] s : new Object[][] {
                {"R1 expected 174.00", 101, LocalDate.of(2027, 3, 1)},
                {"R2 expected 87.00", 102, LocalDate.of(2027, 3, 6)},
                {"R3 expected 0.00", 103, LocalDate.of(2027, 3, 9)} }) {
            Booking b = bookingService.createBooking(regular, (int) s[1], marchIn, marchOut,
                BookingExtras.none());
            payments.pay(b);
            cancelOn((String) s[0], b, (LocalDate) s[2], bookings, payments, selector);
        }

        // R4: P3 (GOLD, Suite, 8 nights from 1 July), cancelled 1 day before
        Booking p3 = bookingService.createBooking(gold, 301,
            LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 9),
            new BookingExtras(false, true, true, null));
        payments.pay(p3);
        cancelOn("R4 expected 1702.56", p3, LocalDate.of(2027, 6, 30), bookings, payments, selector);

        // R5: pending (unpaid) booking
        Booking pending = bookingService.createBooking(regular, 201, marchIn, marchOut,
            BookingExtras.none());
        cancelOn("R5 expected no refund (0.00)", pending, LocalDate.of(2027, 3, 1),
            bookings, payments, selector);
    }

    private static void cancelOn(String label, Booking booking, LocalDate today,
                                 BookingRepository bookings, PaymentService payments,
                                 RefundPolicySelector selector) {
        Clock clock = Clock.fixed(today.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        CancellationService service = new CancellationService(bookings, payments, selector, clock);
        try {
            System.out.println(label + "  ->  actual: " + service.cancel(booking.getId())
                + " (status " + booking.getStatus() + ")");
        } catch (RuntimeException e) {
            System.out.println(label + "  ->  actual: REJECTED (" + e.getMessage() + ")");
        }
    }
}