package refund;

import java.time.LocalDate;
import model.Booking;
import model.Money;

public interface RefundPolicy {
    Money calculateRefund(Booking booking, LocalDate today);
}