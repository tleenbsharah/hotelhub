package payment;

import com.thirdparty.PayFastClient;
import exception.PaymentException;
import model.Money;

public class PayFastAdapter implements PaymentGateway {

    private final PayFastClient client;
    private final String merchantKey;
    private final String currency;

    public PayFastAdapter(PayFastClient client, String merchantKey, String currency) {
        this.client = client;
        this.merchantKey = merchantKey;
        this.currency = currency;
    }

    @Override
    public PaymentResult charge(Money amount, String reference) {
        int code = client.makeTxn(merchantKey, toCents(amount), currency);
        if (code != 0) {
            throw new PaymentException(code == 451
                ? "PayFast declined the payment: amount is over the transaction limit"
                : "PayFast declined the payment: invalid amount");
        }
        return new PaymentResult("PF-" + reference, amount);
    }

    @Override
    public void refund(String transactionId, Money amount) {
        int code = client.reverseTxn(merchantKey, toCents(amount));
        if (code != 0) {
            throw new PaymentException("PayFast could not refund: invalid amount");
        }
    }

    private long toCents(Money amount) {
        return amount.getAmount().movePointRight(2).longValueExact();
    }
}