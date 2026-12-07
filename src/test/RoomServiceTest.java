package test;

import java.io.IOException;
import java.util.Map;

import factory.*;
import model.*;
import repository.*;
import service.RoomService;

public class RoomServiceTest {

    public static void main(String[] args)
            throws IOException {

        // 1. Register factories
        Map<String, RoomFactory> factories = Map.of(
            "SINGLE", new SingleRoomFactory(),
            "DOUBLE", new DoubleRoomFactory(),
            "SUITE", new SuiteRoomFactory()
        );

        // 2. Create loader
        RoomLoader loader = new RoomLoader(factories);

        // 3. Create repository
        RoomRepository repository =
            new InMemoryRoomRepository();

        // 4. Load and save rooms
        for (Room room : loader.loadRooms("rooms.txt")) {
            repository.save(room);
        }

        // 5. Create service
        RoomService service =
            new RoomService(repository);

        System.out.println(
            "Total rooms: "
            + service.getAllRooms().size()
        );

        System.out.println(
            "Bookable rooms: "
            + service.getBookableRooms().size()
        );

        System.out.println(
            "Available SINGLE: "
            + service.getBookableRoomsByType("SINGLE")
                     .size()
        );

        System.out.println(
            "Available DOUBLE: "
            + service.getBookableRoomsByType("DOUBLE")
                     .size()
        );

        System.out.println(
            "Available SUITE: "
            + service.getBookableRoomsByType("SUITE")
                     .size()
        );

        service.findRoom(302).ifPresent(room ->
            System.out.println(
                "Room 302 status: " + room.getStatus()
            )
        );

        System.out.println(
            "Room 999 exists: "
            + service.findRoom(999).isPresent()
        );
    }
}
