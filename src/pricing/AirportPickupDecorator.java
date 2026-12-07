package pricing;

import java.math.BigDecimal;

public class AirportPickupDecorator
        extends PriceDecorator {

    public AirportPickupDecorator(
            PriceCalculator wrapped) {

        super(wrapped);
    }

    @Override
    public BigDecimal calculate(long nights) {

        return wrapped.calculate(nights)
                .add(new BigDecimal("20"));
    }
}
