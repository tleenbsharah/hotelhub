package housekeeping;

import model.Room;

public class HousekeepingTask {

    private final int id;
    private final int bookingId;
    private final Room room;
    private boolean completed;

    public HousekeepingTask(int id, int bookingId, Room room) {
        this.id = id;
        this.bookingId = bookingId;
        this.room = room;
    }

    public int getId() { return id; }
    public int getBookingId() { return bookingId; }
    public Room getRoom() { return room; }
    public boolean isCompleted() { return completed; }

    void complete() { this.completed = true; }

    @Override
    public String toString() {
        return "Task #" + id + " - clean room " + room.getNumber()
            + " (booking #" + bookingId + ") " + (completed ? "[DONE]" : "[OPEN]");
    }
}
