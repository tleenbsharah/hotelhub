package payment;

import model.Money;

public interface PaymentGateway {
    PaymentResult charge(Money amount, String reference);
    void refund(String transactionId, Money amount);
}