package test;

import factory.*;
import model.*;

public class FactoryTest {

    public static void main(String[] args) {

        RoomFactory factory = new SingleRoomFactory();

        Room room1 = factory.createRoom(
            101, RoomStatus.AVAILABLE
        );

        factory = new DoubleRoomFactory();

        Room room2 = factory.createRoom(
            201, RoomStatus.AVAILABLE
        );

        factory = new SuiteRoomFactory();

        Room room3 = factory.createRoom(
            301, RoomStatus.MAINTENANCE
        );

        System.out.println(room1.getType());
        System.out.println(room2.getType());
        System.out.println(room3.getType());
        System.out.println(room3.getStatus());
        System.out.println(room3.isBookable());
    }
}
