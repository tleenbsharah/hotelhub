package refund;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import model.Money;

public class InMemoryRefundLedger implements RefundLedger {

    private final Map<Integer, BigDecimal> refunds = new HashMap<>();

    @Override
    public void record(int bookingId, Money amount) {
        refunds.merge(bookingId, amount.getAmount(), BigDecimal::add);
    }

    @Override
    public Money refundedFor(int bookingId) {
        return new Money(refunds.getOrDefault(bookingId, BigDecimal.ZERO));
    }
}
