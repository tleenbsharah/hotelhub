package test;

import java.time.LocalDate;
import java.util.Map;
import java.util.function.Supplier;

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
import pricing.PricingService;
import pricing.StandardPricingPolicy;
import repository.InMemoryBookingRepository;
import repository.InMemoryRoomRepository;
import repository.RoomRepository;
import service.BookingService;

public class BookingServiceTest {

    public static void main(String[] args) throws Exception {

        RoomRepository rooms = new InMemoryRoomRepository();
        RoomLoader loader = new RoomLoader(Map.of(
            "SINGLE", new SingleRoomFactory(),
            "DOUBLE", new DoubleRoomFactory(),
            "SUITE", new SuiteRoomFactory()));
        for (Room r : loader.loadRooms("rooms.txt")) {
            rooms.save(r);
        }

        BookingService service = new BookingService(
            new InMemoryBookingRepository(), rooms,
            new PricingService(new StandardPricingPolicy()));

        Guest regular = new Guest("Ahmad", new Email("ahmad@mail.com"),
            null, MembershipLevel.REGULAR);
        Guest silver = new Guest("Lina", new Email("lina@mail.com"),
            null, MembershipLevel.SILVER);

        run("P1 expected 174.00", () -> service.createBooking(regular, 101,
            LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 13),
            BookingExtras.none()).getTotalPrice());

        run("P2 expected 231.42", () -> service.createBooking(silver, 201,
            LocalDate.of(2027, 11, 5), LocalDate.of(2027, 11, 7),
            new BookingExtras(true, false, false, null)).getTotalPrice());

        service.createBooking(regular, 201,
            LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 13),
            BookingExtras.none());

        run("L1 expected REJECTED (overlap)", () -> service.createBooking(regular, 201,
            LocalDate.of(2027, 3, 12), LocalDate.of(2027, 3, 14),
            BookingExtras.none()).getStatus());

        run("L2 expected ACCEPTED", () -> service.createBooking(regular, 201,
            LocalDate.of(2027, 3, 13), LocalDate.of(2027, 3, 15),
            BookingExtras.none()).getStatus());

        run("L3 expected REJECTED (maintenance)", () -> service.createBooking(regular, 302,
            LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 13),
            BookingExtras.none()).getStatus());
    }

    private static void run(String label, Supplier<Object> action) {
        try {
            System.out.println(label + "  ->  actual: " + action.get());
        } catch (RuntimeException e) {
            System.out.println(label + "  ->  actual: REJECTED (" + e.getMessage() + ")");
        }
    }
}