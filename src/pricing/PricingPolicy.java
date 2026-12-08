package pricing;

import java.math.BigDecimal;
import model.DateRange;
import model.Guest;

public interface PricingPolicy {

    BigDecimal applyAdjustments(
        BigDecimal subtotal,
        Guest guest,
        DateRange dates
    );
}