package repository;

import java.util.List;
import java.util.Optional;
import model.Room;

public interface RoomRepository {

    void save(Room room);

    Optional<Room> findByNumber(int roomNumber);

    List<Room> findAll();

    void delete(int roomNumber);
}
