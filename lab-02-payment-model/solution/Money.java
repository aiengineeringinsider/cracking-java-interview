package lab02;

import java.math.*;
import java.util.*;

/** An amount with its currency. Two equal amounts are always equal objects. */
public record Money(BigDecimal amount, Currency currency) {
    public Money {
        Objects.requireNonNull(currency, "currency");
        // One scale for each currency, thus 2.0 and 2.00 become the same value.
        // UNNECESSARY refuses an amount such as 1.005 and does not round it in secret.
        amount = amount.setScale(currency.getDefaultFractionDigits(), RoundingMode.UNNECESSARY);
    }

    public static Money of(String amount, String currency) {
        return new Money(new BigDecimal(amount), Currency.getInstance(currency));
    }

    public Money plus(Money other) {
        if (!currency.equals(other.currency))
            throw new IllegalArgumentException(currency + " plus " + other.currency);
        return new Money(amount.add(other.amount), currency);
    }

    /** The given percentage, rounded half to even. */
    public Money percent(String percent) {
        var exact = amount.multiply(new BigDecimal(percent)).movePointLeft(2);
        return new Money(exact.setScale(amount.scale(), RoundingMode.HALF_EVEN), currency);
    }

    @Override public String toString() { return amount + " " + currency; }
}
