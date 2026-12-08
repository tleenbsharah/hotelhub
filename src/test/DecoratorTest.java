package test;

import model.*;
import pricing.*;

public class DecoratorTest {

    public static void main(String[] args) {

        Room room = new SingleRoom(
            101, RoomStatus.AVAILABLE
        );

        long nights = 3;

        PriceCalculator price =
            new BasePriceCalculator(room);

        System.out.println(
            "Base price: " + price.calculate(nights)
        );

        price = new ExtraBedDecorator(price);

        System.out.println(
            "With extra bed: " + price.calculate(nights)
        );

        price = new AirportPickupDecorator(price);

        System.out.println(
            "With airport pickup: "
            + price.calculate(nights)
        );

        price = new LateCheckoutDecorator(price);

        System.out.println(
            "With late checkout: "
            + price.calculate(nights)
        );
    }
}
