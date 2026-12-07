package factory;

import model.Room;
import model.RoomStatus;
import model.DoubleRoom;

public class DoubleRoomFactory implements RoomFactory {

    @Override
    public Room createRoom(int number, RoomStatus status) {

        return new DoubleRoom(number, status);
    }
}
