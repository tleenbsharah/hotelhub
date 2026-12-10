package ui;

import app.HotelSystem;
import housekeeping.HousekeepingTask;

public class HousekeepingMenu extends Menu {

    private final HotelSystem hotel;

    public HousekeepingMenu(Prompter in, HotelSystem hotel) {
        super(in, "HOUSEKEEPING");
        this.hotel = hotel;
        add("List open tasks", () -> print(hotel.housekeeping().openTasks()));
        add("List all tasks", () -> print(hotel.housekeeping().allTasks()));
        add("Mark room as cleaned", this::clean);
    }

    private void print(java.util.List<HousekeepingTask> tasks) {
        if (tasks.isEmpty()) in.say(" (no tasks)");
        tasks.forEach(t -> in.say(" " + t));
    }

    private void clean() {
        int room = in.askInt("Room number");
        hotel.housekeeping().markCleaned(room);
        in.say("Room " + room + " is now " + hotel.rooms().findByNumber(room).orElseThrow().getStatus());
    }
}
