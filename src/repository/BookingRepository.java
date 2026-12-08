package repository;

import java.util.List;
import java.util.Optional;
import model.Booking;

public interface BookingRepository {
    int nextId();
    void save(Booking booking);
    Optional<Booking> findById(int id);
    List<Booking> findAll();
    List<Booking> findByRoom(int roomNumber);
}