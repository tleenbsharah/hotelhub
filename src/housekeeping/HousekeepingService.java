package housekeeping;

import java.util.List;
import java.util.Objects;

import exception.HousekeepingException;
import model.Booking;
import model.Room;
import model.RoomStatus;
import repository.RoomRepository;

public class HousekeepingService {

    private final HousekeepingTaskRepository tasks;
    private final RoomRepository rooms;

    public HousekeepingService(HousekeepingTaskRepository tasks, RoomRepository rooms) {
        this.tasks = Objects.requireNonNull(tasks);
        this.rooms = Objects.requireNonNull(rooms);
    }

    /** Called when a booking is checked out. */
    public HousekeepingTask createTaskFor(Booking booking) {
        HousekeepingTask task = new HousekeepingTask(
            tasks.nextId(), booking.getId(), booking.getRoom());
        tasks.save(task);
        return task;
    }

    /** Used by undo of check-out. */
    public void removeTaskFor(int bookingId) {
        tasks.findByBooking(bookingId).ifPresent(t -> tasks.delete(t.getId()));
    }

    public List<HousekeepingTask> openTasks() {
        return tasks.findAll().stream().filter(t -> !t.isCompleted()).toList();
    }

    public List<HousekeepingTask> allTasks() {
        return tasks.findAll();
    }

    /** Housekeeping marks a room as cleaned: task completed, room AVAILABLE. */
    public void markCleaned(int roomNumber) {
        Room room = rooms.findByNumber(roomNumber)
            .orElseThrow(() -> new HousekeepingException("Room " + roomNumber + " does not exist"));
        HousekeepingTask task = tasks.findOpenByRoom(roomNumber)
            .orElseThrow(() -> new HousekeepingException(
                "Room " + roomNumber + " has no open cleaning task"));
        task.complete();
        room.setStatus(RoomStatus.AVAILABLE);
    }
}
