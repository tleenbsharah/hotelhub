package test;

import java.time.LocalDate;
import java.util.Map;

import com.thirdparty.GlobalPayGateway;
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
import payment.GlobalPayAdapter;
import payment.PayFastAdapter;
import pricing.PricingService;
import pricing.StandardPricingPolicy;
import repository.InMemoryBookingRepository;
import repository.InMemoryRoomRepository;
import repository.RoomRepository;
import service.BookingService;
import service.PaymentService;

public class PaymentServiceTest {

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

        PaymentService payments = new PaymentService(Map.of(
            "PAYFAST", new PayFastAdapter(new PayFastClient(), "pf-key", "USD"),
            "GLOBALPAY", new GlobalPayAdapter(new GlobalPayGateway(), "gp-token", "USD")),
            "PAYFAST");

        Guest guest = new Guest("Ahmad", new Email("ahmad@mail.com"),
            null, MembershipLevel.REGULAR);

        Booking p1 = bookings.createBooking(guest, 101,
            LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 13), BookingExtras.none());
        Booking y2 = bookings.createBooking(guest, 301,
            LocalDate.of(2027, 11, 1), LocalDate.of(2027, 11, 21), BookingExtras.none());

        payments.pay(p1);
        System.out.println("Y1 expected CONFIRMED -> actual: " + p1.getStatus());

        payments.switchProvider("GLOBALPAY");
        try {
            payments.pay(y2);
        } catch (RuntimeException e) {
            System.out.println("Y2 total " + y2.getTotalPrice() + " (expected 3784.50), declined: "
                + e.getMessage() + " -> status " + y2.getStatus() + " (expected PENDING)");
        }

        payments.switchProvider("PAYFAST");
        payments.pay(y2);
        System.out.println("Y3 expected CONFIRMED -> actual: " + y2.getStatus());
    }
}