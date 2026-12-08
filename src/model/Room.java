package model;

import java.math.BigDecimal;

public abstract class Room {

    private final int number;
    private RoomStatus status;

    public Room(int number, RoomStatus status) {

        if (number <= 0 || status == null) {
            throw new IllegalArgumentException(
                "Invalid room data"
            );
        }

        this.number = number;
        this.status = status;
    }

    public int getNumber() {
        return number;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        if (status == null) {
            throw new IllegalArgumentException(
                "Invalid room status"
            );
        }

        this.status = status;
    }

    public boolean isBookable() {
        return status != RoomStatus.MAINTENANCE;
    }

    public abstract BigDecimal calculateCharges(
        long nights
    );

    public abstract String getType();
}
