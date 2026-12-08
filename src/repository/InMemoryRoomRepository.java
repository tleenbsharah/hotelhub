package repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import model.Room;

public class InMemoryRoomRepository
        implements RoomRepository {

    private final Map<Integer, Room> rooms =
        new LinkedHashMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.getNumber(), room);
    }

    @Override
    public Optional<Room> findByNumber(
            int roomNumber) {

        return Optional.ofNullable(
            rooms.get(roomNumber)
        );
    }

    @Override
    public List<Room> findAll() {

        return Collections.unmodifiableList(
            new ArrayList<>(rooms.values())
        );
    }

    @Override
    public void delete(int roomNumber) {
        rooms.remove(roomNumber);
    }
}
