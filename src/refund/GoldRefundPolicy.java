package refund;

import java.time.LocalDate;
import model.Booking;
import model.Money;

public class GoldRefundPolicy implements RefundPolicy {

    @Override
    public Money calculateRefund(Booking booking, LocalDate today) {
        return booking.getTotalPrice();
    }
}