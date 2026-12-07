package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {

    private final BigDecimal amount;

    public Money(BigDecimal amount) {

        if (amount == null) {
            throw new IllegalArgumentException(
                "Amount is required"
            );
        }

        this.amount = amount.setScale(
            2, RoundingMode.HALF_UP
        );
    }

    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return amount.toPlainString();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || obj.getClass() != Money.class) {
            return false;
        }

        Money other = (Money) obj;
        return amount.equals(other.amount);
    }

    @Override
    public int hashCode() {
        return amount.hashCode();
    }
}
