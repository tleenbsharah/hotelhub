package housekeeping;

import java.util.List;
import java.util.Optional;

public interface HousekeepingTaskRepository {
    int nextId();
    void save(HousekeepingTask task);
    void delete(int taskId);
    Optional<HousekeepingTask> findById(int taskId);
    Optional<HousekeepingTask> findOpenByRoom(int roomNumber);
    Optional<HousekeepingTask> findByBooking(int bookingId);
    List<HousekeepingTask> findAll();
}
