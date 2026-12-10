package refund;

import model.Money;

/** Remembers how much was actually paid back per booking (needed by reports and by undo rules). */
public interface RefundLedger {
    void record(int bookingId, Money amount);
    Money refundedFor(int bookingId);
}
