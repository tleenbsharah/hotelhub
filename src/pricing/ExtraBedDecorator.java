package pricing;

import java.math.BigDecimal;

public class ExtraBedDecorator
        extends PriceDecorator {

    public ExtraBedDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    public BigDecimal calculate(long nights) {

        BigDecimal extraBedCost =
            new BigDecimal("15")
                .multiply(BigDecimal.valueOf(nights));

        return wrapped.calculate(nights)
                .add(extraBedCost);
    }
}
