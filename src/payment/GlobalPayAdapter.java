package payment;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.GlobalPayGateway.GlobalPayException;
import exception.PaymentException;
import model.Money;

public class GlobalPayAdapter implements PaymentGateway {

    private final GlobalPayGateway gateway;
    private final String apiToken;
    private final String currency;

    public GlobalPayAdapter(GlobalPayGateway gateway, String apiToken, String currency) {
        this.gateway = gateway;
        this.apiToken = apiToken;
        this.currency = currency;
    }

    @Override
    public PaymentResult charge(Money amount, String reference) {
        try {
            String txId = gateway.charge(apiToken, amount.getAmount(), currency, reference);
            return new PaymentResult(txId, amount);
        } catch (GlobalPayException e) {
            throw new PaymentException("GlobalPay: " + e.getMessage());
        }
    }

    @Override
    public void refund(String transactionId, Money amount) {
        try {
            gateway.refund(apiToken, transactionId, amount.getAmount());
        } catch (GlobalPayException e) {
            throw new PaymentException("GlobalPay: " + e.getMessage());
        }
    }
}