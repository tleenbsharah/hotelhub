package payment;

import model.Money;

public final class PaymentResult {

    private final String transactionId;
    private final Money amount;

    public PaymentResult(String transactionId, Money amount) {
        this.transactionId = transactionId;
        this.amount = amount;
    }

    public String getTransactionId() { return transactionId; }
    public Money getAmount() { return amount; }
}