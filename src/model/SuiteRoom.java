package model;

import java.math.BigDecimal;

public class SuiteRoom extends Room {

    public SuiteRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public BigDecimal calculateCharges(long nights) {

        BigDecimal roomPrice = new BigDecimal("150");
        BigDecimal butler = new BigDecimal("30");
        BigDecimal basket = new BigDecimal("25");

        return roomPrice.add(butler)
            .multiply(BigDecimal.valueOf(nights))
            .add(basket);
    }

    @Override
    public String getType() {
        return "SUITE";
    }
}
