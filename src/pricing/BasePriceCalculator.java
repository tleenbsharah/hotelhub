package pricing;

import java.math.BigDecimal;
import model.Room;

public class BasePriceCalculator
        implements PriceCalculator {

    private final Room room;

    public BasePriceCalculator(Room room) {
        this.room = room;
    }

    @Override
    public BigDecimal calculate(long nights) {

        return room.calculateCharges(nights);
    }
}
