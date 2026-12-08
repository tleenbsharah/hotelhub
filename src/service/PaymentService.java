package service;

import java.util.HashMap;
import java.util.Map;

import exception.PaymentException;
import model.Booking;
import model.Money;
import payment.PaymentGateway;
import payment.PaymentResult;

public class PaymentService {

    private record PaymentRecord(String provider, String transactionId) { }

    private final Map<String, PaymentGateway> gateways;
    private final Map<Integer, PaymentRecord> records = new HashMap<>();
    private String activeProvider;

    public PaymentService(Map<String, PaymentGateway> gateways, String activeProvider) {
        this.gateways = Map.copyOf(gateways);
        switchProvider(activeProvider);
    }

    public void switchProvider(String provider) {
        if (!gateways.containsKey(provider)) {
            throw new PaymentException("Unknown payment provider: " + provider);
        }
        this.activeProvider = provider;
    }

    public String getActiveProvider() {
        return activeProvider;
    }
    
        public boolean hasPayment(int bookingId) {
        return records.containsKey(bookingId);
    }

    public PaymentResult pay(Booking booking) {
        PaymentGateway gateway = gateways.get(activeProvider);
        PaymentResult result =
            gateway.charge(booking.getTotalPrice(), "BOOKING-" + booking.getId());

        try {
            booking.pay();
        } catch (RuntimeException e) {
            gateway.refund(result.getTransactionId(), booking.getTotalPrice());
            throw e;
        }

        records.put(booking.getId(),
            new PaymentRecord(activeProvider, result.getTransactionId()));
        return result;
    }

    public void refund(int bookingId, Money amount) {
        PaymentRecord record = records.get(bookingId);
        if (record == null) {
            throw new PaymentException("No payment found for booking " + bookingId);
        }
        if (amount.getAmount().signum() == 0) {
            return;
        }
        gateways.get(record.provider()).refund(record.transactionId(), amount);
    }
}