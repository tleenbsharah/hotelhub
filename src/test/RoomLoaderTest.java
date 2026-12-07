package test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import factory.*;
import model.*;

public class RoomLoaderTest {

    public static void main(String[] args) {

        Map<String, RoomFactory> factories = Map.of(
            "SINGLE", new SingleRoomFactory(),
            "DOUBLE", new DoubleRoomFactory(),
            "SUITE", new SuiteRoomFactory()
        );

        RoomLoader loader = new RoomLoader(factories);

        try {

            List<Room> rooms = loader.loadRooms("rooms.txt");

            System.out.println("Total rooms: " + rooms.size());

            int available = 0;

            for (Room room : rooms) {

                System.out.println(
                    room.getNumber() + " | "
                    + room.getType() + " | "
                    + room.getStatus()
                );

                if (room.getStatus() == RoomStatus.AVAILABLE) {
                    available++;
                }
            }

            System.out.println("Available rooms: " + available);

        } catch (IOException e) {

            System.out.println(
                "Could not read rooms file: " + e.getMessage()
            );
        }
    }
}
