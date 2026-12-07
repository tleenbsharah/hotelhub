package pricing;

import java.math.BigDecimal;
import model.DateRange;
import model.Guest;

public class RamadanPricingPolicy
        implements PricingPolicy {

    @Override
    public BigDecimal applyAdjustments(
            BigDecimal subtotal,
            Guest guest,
            DateRange dates) {

        return subtotal.multiply(
            new BigDecimal("0.85")
        );
    }
}