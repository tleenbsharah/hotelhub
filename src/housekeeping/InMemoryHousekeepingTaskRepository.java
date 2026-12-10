package housekeeping;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryHousekeepingTaskRepository implements HousekeepingTaskRepository {

    private final Map<Integer, HousekeepingTask> tasks = new LinkedHashMap<>();
    private int lastId = 0;

    @Override public int nextId() { return ++lastId; }

    @Override public void save(HousekeepingTask task) { tasks.put(task.getId(), task); }

    @Override public void delete(int taskId) { tasks.remove(taskId); }

    @Override public Optional<HousekeepingTask> findById(int taskId) {
        return Optional.ofNullable(tasks.get(taskId));
    }

    @Override public Optional<HousekeepingTask> findOpenByRoom(int roomNumber) {
        return tasks.values().stream()
            .filter(t -> !t.isCompleted() && t.getRoom().getNumber() == roomNumber)
            .findFirst();
    }

    @Override public Optional<HousekeepingTask> findByBooking(int bookingId) {
        return tasks.values().stream()
            .filter(t -> t.getBookingId() == bookingId)
            .findFirst();
    }

    @Override public List<HousekeepingTask> findAll() { return List.copyOf(tasks.values()); }
}
