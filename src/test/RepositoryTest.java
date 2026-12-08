package test;

import model.*;
import repository.*;

public class RepositoryTest {

    public static void main(String[] args) {

        RoomRepository repository =
            new InMemoryRoomRepository();

        // Save rooms
        repository.save(
            new SingleRoom(
                101, RoomStatus.AVAILABLE
            )
        );

        repository.save(
            new DoubleRoom(
                201, RoomStatus.AVAILABLE
            )
        );

        repository.save(
            new SuiteRoom(
                302, RoomStatus.MAINTENANCE
            )
        );

        // Count rooms
        System.out.println(
            "Total rooms: "
            + repository.findAll().size()
        );

        // Find existing room
        repository.findByNumber(101)
            .ifPresent(room ->
                System.out.println(
                    "Found room: "
                    + room.getNumber()
                    + " | "
                    + room.getType()
                )
            );

        // Find missing room
        System.out.println(
            "Room 999 exists: "
            + repository.findByNumber(999)
                        .isPresent()
        );

        // Print all rooms
        for (Room room : repository.findAll()) {

            System.out.println(
                room.getNumber() + " | "
                + room.getType() + " | "
                + room.getStatus()
            );
        }

        // Delete room
        repository.delete(201);

        System.out.println(
            "After delete: "
            + repository.findAll().size()
        );

        // Test unmodifiable list
        try {
            repository.findAll().clear();

        } catch (UnsupportedOperationException e) {

            System.out.println(
                "Room list is protected"
            );
        }
    }
}
