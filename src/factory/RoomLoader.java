package factory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import model.Room;
import model.RoomStatus;

public class RoomLoader {

    private final Map<String, RoomFactory> factories;

    public RoomLoader(Map<String, RoomFactory> factories) {
        this.factories = Map.copyOf(factories);
    }

    public List<Room> loadRooms(String fileName)
            throws IOException {

        List<Room> rooms = new ArrayList<>();

        List<String> lines =
                Files.readAllLines(Path.of(fileName));

        for (String line : lines) {

            line = line.trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split(";", -1);

            if (parts.length < 2 || parts.length > 3) {
                throw new IllegalArgumentException(
                    "Invalid room configuration: " + line
                );
            }

            String type = parts[0].trim();

            int number = Integer.parseInt(parts[1].trim());

            RoomStatus status = RoomStatus.AVAILABLE;

            if (parts.length == 3) {
                status = RoomStatus.valueOf(parts[2].trim());
            }

            RoomFactory factory = factories.get(type);

            if (factory == null) {
                throw new IllegalArgumentException(
                    "Unknown room type: " + type
                );
            }

            Room room = factory.createRoom(number, status);

            rooms.add(room);
        }

        return rooms;
    }
}
