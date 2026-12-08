package refund;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import model.Booking;
import model.Money;

public class StandardRefundPolicy implements RefundPolicy {

    @Override
    public Money calculateRefund(Booking booking, LocalDate today) {
        long days = ChronoUnit.DAYS.between(today, booking.getDates().getCheckIn());

        BigDecimal percent;
        if (days >= 7) {
            percent = BigDecimal.ONE;
        } else if (days >= 2) {
            percent = new BigDecimal("0.50");
        } else {
            percent = BigDecimal.ZERO;
        }

        return new Money(booking.getTotalPrice().getAmount().multiply(percent));
    }
}