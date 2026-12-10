package app;

import java.io.IOException;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

import audit.AuditLog;
import audit.InMemoryAuditLog;
import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;
import command.CommandHistory;
import factory.DoubleRoomFactory;
import factory.RoomFactory;
import factory.RoomLoader;
import factory.SingleRoomFactory;
import factory.SuiteRoomFactory;
import housekeeping.HousekeepingService;
import housekeeping.InMemoryHousekeepingTaskRepository;
import model.MembershipLevel;
import model.Room;
import notification.AuditLogObserver;
import notification.BookingEventPublisher;
import notification.ConsoleEmailSender;
import notification.ConsoleSmsSender;
import notification.EmailObserver;
import notification.EmailSender;
import notification.HousekeepingObserver;
import notification.SmsObserver;
import notification.SmsSender;
import payment.GlobalPayAdapter;
import payment.PayFastAdapter;
import payment.PaymentGateway;
import pricing.PricingPolicy;
import pricing.PricingService;
import pricing.RamadanPricingPolicy;
import pricing.StandardPricingPolicy;
import refund.GoldRefundPolicy;
import refund.InMemoryRefundLedger;
import refund.RefundLedger;
import refund.RefundPolicySelector;
import refund.StandardRefundPolicy;
import repository.BookingRepository;
import repository.InMemoryBookingRepository;
import repository.InMemoryRoomRepository;
import repository.RoomRepository;
import service.BookingLifecycleService;
import service.BookingService;
import service.CancellationService;
import service.PaymentService;
import service.ReportExporter;
import service.ReportService;
import ui.AcceptanceScenarios;
import ui.ConsoleMenu;
import ui.HousekeepingMenu;
import ui.ManagerMenu;
import ui.Prompter;
import ui.ReceptionistMenu;
import util.AdjustableClock;

/** Composition root: the only place that creates concrete infrastructure objects. */
public class Main {

    private static final String ROOMS_FILE = "rooms.txt";

    public static void main(String[] args) throws IOException {
        HotelSystem system = wire(ROOMS_FILE, new ConsoleEmailSender(), new ConsoleSmsSender());
        Prompter in = new Prompter(new Scanner(System.in), System.out);

        new ConsoleMenu(in,
            new ReceptionistMenu(in, system),
            new HousekeepingMenu(in, system),
            new ManagerMenu(in, system),
            new AcceptanceScenarios(() -> {
                try {
                    return wire(ROOMS_FILE, new ConsoleEmailSender(), new ConsoleSmsSender());
                } catch (IOException e) {
                    throw new IllegalStateException("Cannot load " + ROOMS_FILE, e);
                }
            })
        ).run();
    }

    /** Builds a complete, independent HotelHub. */
    public static HotelSystem wire(String roomsFile, EmailSender email, SmsSender sms)
            throws IOException {

        AdjustableClock clock = new AdjustableClock(Clock.systemDefaultZone());

        // rooms (Factory Method)
        RoomRepository rooms = new InMemoryRoomRepository();
        Map<String, RoomFactory> factories = new LinkedHashMap<>();
        factories.put("SINGLE", new SingleRoomFactory());
        factories.put("DOUBLE", new DoubleRoomFactory());
        factories.put("SUITE", new SuiteRoomFactory());
        for (Room room : new RoomLoader(factories).loadRooms(roomsFile)) {
            rooms.save(room);
        }

        // pricing (Strategy)
        Map<String, PricingPolicy> policies = new LinkedHashMap<>();
        policies.put("STANDARD", new StandardPricingPolicy());
        policies.put("RAMADAN", new RamadanPricingPolicy());
        PricingService pricing = new PricingService(policies.get("STANDARD"));

        // payments (Adapter)
        Map<String, PaymentGateway> gateways = new LinkedHashMap<>();
        gateways.put("PAYFAST", new PayFastAdapter(new PayFastClient(), "pf-merchant-key", "USD"));
        gateways.put("GLOBALPAY", new GlobalPayAdapter(new GlobalPayGateway(), "gp-api-token", "USD"));
        PaymentService payments = new PaymentService(gateways, "PAYFAST");

        // refunds (Strategy)
        RefundPolicySelector selector = new RefundPolicySelector(new StandardRefundPolicy(),
            Map.of(MembershipLevel.GOLD, new GoldRefundPolicy()));
        RefundLedger refundLedger = new InMemoryRefundLedger();

        // storage
        BookingRepository bookings = new InMemoryBookingRepository();

        // services
        BookingService bookingService = new BookingService(bookings, rooms, pricing);
        CancellationService cancellations = new CancellationService(bookings, payments, selector, clock);

        // housekeeping + audit
        AuditLog audit = new InMemoryAuditLog(clock);
        HousekeepingService housekeeping = new HousekeepingService(
            new InMemoryHousekeepingTaskRepository(), rooms);

        // observers
        BookingEventPublisher publisher = new BookingEventPublisher();
        publisher.subscribe(new EmailObserver(email));
        publisher.subscribe(new SmsObserver(sms));
        publisher.subscribe(new HousekeepingObserver(housekeeping));
        publisher.subscribe(new AuditLogObserver(audit));

        BookingLifecycleService lifecycle = new BookingLifecycleService(
            bookingService, payments, cancellations, bookings, refundLedger, publisher, clock);

        return new HotelSystem(clock, rooms, bookings, lifecycle, payments, gateways.keySet(),
            pricing, policies, housekeeping, new CommandHistory(audit),
            new ReportService(bookings, rooms, refundLedger), new ReportExporter(),
            audit, email, sms);
    }
}
