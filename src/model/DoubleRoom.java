package model;

import java.math.BigDecimal;

public class DoubleRoom extends Room {

    public DoubleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public BigDecimal calculateCharges(long nights) {

        BigDecimal roomPrice = new BigDecimal("80");
        BigDecimal breakfast = new BigDecimal("10");

        return roomPrice.add(breakfast)
            .multiply(BigDecimal.valueOf(nights));
    }

    @Override
    public String getType() {
        return "DOUBLE";
    }
}
