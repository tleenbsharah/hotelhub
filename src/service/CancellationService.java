package service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

import exception.InvalidBookingException;
import model.Booking;
import model.Money;
import refund.RefundPolicySelector;
import repository.BookingRepository;

public class CancellationService {

    private final BookingRepository bookings;
    private final PaymentService payments;
    private final RefundPolicySelector selector;
    private final Clock clock;

    public CancellationService(BookingRepository bookings, PaymentService payments,
                               RefundPolicySelector selector, Clock clock) {
        this.bookings = Objects.requireNonNull(bookings);
        this.payments = Objects.requireNonNull(payments);
        this.selector = Objects.requireNonNull(selector);
        this.clock = Objects.requireNonNull(clock);
    }

    public Money cancel(int bookingId) {
        Booking booking = bookings.findById(bookingId)
            .orElseThrow(() -> new InvalidBookingException("Booking " + bookingId + " not found"));

        LocalDate today = LocalDate.now(clock);

        booking.cancel();   // the State decides if cancelling is allowed

        if (!payments.hasPayment(bookingId)) {
            return new Money(BigDecimal.ZERO);   // unpaid booking: nothing to refund
        }

        Money refund = selector.policyFor(booking.getGuest().getMembership())
                               .calculateRefund(booking, today);
        payments.refund(bookingId, refund);
        return refund;
    }
}