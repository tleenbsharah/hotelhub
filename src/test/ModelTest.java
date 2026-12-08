package test;

import model.*;
import java.time.LocalDate;

public class ModelTest {

    public static void main(String[] args) {

        Room single = new SingleRoom(
            101, RoomStatus.AVAILABLE
        );

        Room doubleRoom = new DoubleRoom(
            201, RoomStatus.AVAILABLE
        );

        Room suite = new SuiteRoom(
            301, RoomStatus.AVAILABLE
        );

        System.out.println(
            "Single: " + single.calculateCharges(3)
        );

        System.out.println(
            "Double: " + doubleRoom.calculateCharges(2)
        );

        System.out.println(
            "Suite: " + suite.calculateCharges(8)
        );

        Guest guest = new Guest(
            "Ahmad",
            new Email("ahmad@mail.com"),
            null,
            MembershipLevel.REGULAR
        );

        System.out.println(
            "Guest: " + guest.getName()
        );

        System.out.println(
            "Has phone: " + guest.hasPhone()
        );

        DateRange dates = new DateRange(
            LocalDate.of(2026, 3, 10),
            LocalDate.of(2026, 3, 13)
        );

        System.out.println(
            "Nights: " + dates.getNights()
        );

        DateRange other = new DateRange(
            LocalDate.of(2026, 3, 12),
            LocalDate.of(2026, 3, 14)
        );

        System.out.println(
            "Overlap: " + dates.overlaps(other)
        );

        Room maintenance = new SuiteRoom(
            302, RoomStatus.MAINTENANCE
        );

        System.out.println(
            "Room 302 bookable: "
            + maintenance.isBookable()
        );

        try {
            new Email("ahmad.mail.com");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
