package pricing;

import java.math.BigDecimal;
import java.util.Objects;

import model.DateRange;
import model.Guest;
import model.Money;

public class PricingService {

    private PricingPolicy policy;

    public PricingService(PricingPolicy policy) {
        this.policy = Objects.requireNonNull(policy);
    }

    public void setPolicy(PricingPolicy policy) {
        this.policy = Objects.requireNonNull(policy);
    }

    public Money calculateTotal(
            PriceCalculator calculator,
            Guest guest,
            DateRange dates) {

        // 1. Room charges + extras
        BigDecimal subtotal =
            calculator.calculate(dates.getNights());

        // 2. Apply active pricing policy
        BigDecimal adjusted =
            policy.applyAdjustments(
                subtotal, guest, dates
            );

        // 3. Apply VAT
        BigDecimal total = adjusted.multiply(
            new BigDecimal("1.16")
        );

        // 4. Round final amount
        return new Money(total);
    }
}