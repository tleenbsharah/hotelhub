package model;

import java.math.BigDecimal;

public class SingleRoom extends Room {

    public SingleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public BigDecimal calculateCharges(long nights) {

        return new BigDecimal("50")
            .multiply(BigDecimal.valueOf(nights));
    }

    @Override
    public String getType() {
        return "SINGLE";
    }
}
