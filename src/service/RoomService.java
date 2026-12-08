package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import model.Room;
import repository.RoomRepository;

public class RoomService {

    private final RoomRepository repository;

    public RoomService(RoomRepository repository) {
        this.repository = repository;
    }

    public List<Room> getAllRooms() {
        return repository.findAll();
    }

    public Optional<Room> findRoom(int number) {
        return repository.findByNumber(number);
    }

    public List<Room> getBookableRooms() {

        List<Room> result = new ArrayList<>();

        for (Room room : repository.findAll()) {

            if (room.isBookable()) {
                result.add(room);
            }
        }

        return List.copyOf(result);
    }

    public List<Room> getBookableRoomsByType(
            String type) {

        List<Room> result = new ArrayList<>();

        for (Room room : repository.findAll()) {

            if (room.isBookable()
                    && room.getType().equals(type)) {

                result.add(room);
            }
        }

        return List.copyOf(result);
    }
}
