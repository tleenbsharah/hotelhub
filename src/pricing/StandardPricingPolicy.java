package pricing;

import java.math.BigDecimal;
import model.DateRange;
import model.Guest;
import model.MembershipLevel;

public class StandardPricingPolicy
        implements PricingPolicy {

    @Override
    public BigDecimal applyAdjustments(
            BigDecimal subtotal,
            Guest guest,
            DateRange dates) {

        BigDecimal total = subtotal;

        // 1. Summer season
        int month = dates.getCheckIn()
                         .getMonthValue();

        if (month == 7 || month == 8) {
            total = total.multiply(
                new BigDecimal("1.20")
            );
        }

        // 2. Long stay discount
        if (dates.getNights() >= 7) {
            total = total.multiply(
                new BigDecimal("0.90")
            );
        }

        // 3. Membership discount
        if (guest.getMembership()
                == MembershipLevel.SILVER) {

            total = total.multiply(
                new BigDecimal("0.95")
            );

        } else if (guest.getMembership()
                == MembershipLevel.GOLD) {

            total = total.multiply(
                new BigDecimal("0.90")
            );
        }

        return total;
    }
}