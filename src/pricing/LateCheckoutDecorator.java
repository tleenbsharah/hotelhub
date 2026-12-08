package pricing;

import java.math.BigDecimal;

public class LateCheckoutDecorator
        extends PriceDecorator {

    public LateCheckoutDecorator(
            PriceCalculator wrapped) {

        super(wrapped);
    }

    @Override
    public BigDecimal calculate(long nights) {

        return wrapped.calculate(nights)
                .add(new BigDecimal("25"));
    }
}
