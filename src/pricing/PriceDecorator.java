package pricing;

public abstract class PriceDecorator
        implements PriceCalculator {

    protected final PriceCalculator wrapped;

    public PriceDecorator(PriceCalculator wrapped) {

        this.wrapped = wrapped;
    }
}
