package factory;

import model.Room;
import model.RoomStatus;

public interface RoomFactory {

    Room createRoom(int number, RoomStatus status);

}
