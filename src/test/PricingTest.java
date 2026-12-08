package test;

import java.time.LocalDate;
import model.*;
import pricing.*;

public class PricingTest {

    public static void main(String[] args) {

        PricingService service =
            new PricingService(
                new StandardPricingPolicy()
            );

        Guest regular = new Guest(
            "Ahmad",
            new Email("ahmad@mail.com"),
            null,
            MembershipLevel.REGULAR
        );

        Guest silver = new Guest(
            "Sara",
            new Email("sara@mail.com"),
            null,
            MembershipLevel.SILVER
        );

        Guest gold = new Guest(
            "Lina",
            new Email("lina@mail.com"),
            null,
            MembershipLevel.GOLD
        );

        Room single = new SingleRoom(
            101, RoomStatus.AVAILABLE
        );

        Room doubleRoom = new DoubleRoom(
            201, RoomStatus.AVAILABLE
        );

        Room suite = new SuiteRoom(
            301, RoomStatus.AVAILABLE
        );

        // P1
        DateRange dates1 = new DateRange(
            LocalDate.of(2026, 3, 10),
            LocalDate.of(2026, 3, 13)
        );

        Money p1 = service.calculateTotal(
            new BasePriceCalculator(single),
            regular,
            dates1
        );

        System.out.println(
            "P1: " + p1 + " | Expected: 174.00"
        );

        // P2
        DateRange dates2 = new DateRange(
            LocalDate.of(2026, 11, 5),
            LocalDate.of(2026, 11, 7)
        );

        PriceCalculator price2 =
            new ExtraBedDecorator(
                new BasePriceCalculator(doubleRoom)
            );

        Money p2 = service.calculateTotal(
            price2, silver, dates2
        );

        System.out.println(
            "P2: " + p2 + " | Expected: 231.42"
        );

        // P3
        DateRange dates3 = new DateRange(
            LocalDate.of(2026, 7, 1),
            LocalDate.of(2026, 7, 9)
        );

        PriceCalculator price3 =
            new BasePriceCalculator(suite);

        price3 = new AirportPickupDecorator(price3);
        price3 = new LateCheckoutDecorator(price3);

        Money p3 = service.calculateTotal(
            price3, gold, dates3
        );

        System.out.println(
            "P3: " + p3 + " | Expected: 1702.56"
        );

        // Switch to Ramadan policy
        service.setPolicy(
            new RamadanPricingPolicy()
        );

        // P4
        DateRange dates4 = new DateRange(
            LocalDate.of(2026, 2, 15),
            LocalDate.of(2026, 2, 18)
        );

        Money p4 = service.calculateTotal(
            new BasePriceCalculator(doubleRoom),
            regular,
            dates4
        );

        System.out.println(
            "P4: " + p4 + " | Expected: 266.22"
        );

        // P5: Previously calculated price
        System.out.println(
            "P5: " + p2 + " | Expected: 231.42"
        );
    }
}