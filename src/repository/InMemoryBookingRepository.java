package repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import model.Booking;

public class InMemoryBookingRepository implements BookingRepository {

    private final Map<Integer, Booking> bookings = new LinkedHashMap<>();
    private int lastId = 0;

    @Override
    public int nextId() {
        return ++lastId;
    }

    @Override
    public void save(Booking booking) {
        bookings.put(booking.getId(), booking);
    }

    @Override
    public Optional<Booking> findById(int id) {
        return Optional.ofNullable(bookings.get(id));
    }

    @Override
    public List<Booking> findAll() {
        return List.copyOf(bookings.values());
    }

    @Override
    public List<Booking> findByRoom(int roomNumber) {
        return bookings.values().stream()
            .filter(b -> b.getRoom().getNumber() == roomNumber)
            .toList();
    }
}