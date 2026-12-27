package lab02;

import java.math.*;
import java.util.*;

/** An amount with its currency. Two equal amounts are always equal objects. */
public record Money(BigDecimal amount, Currency currency) {
    // TODO: one scale for each currency, and no secret rounding

    public static Money of(String amount, String currency) {
        return new Money(new BigDecimal(amount), Currency.getInstance(currency));
    }

    public Money plus(Money other) {
        throw new UnsupportedOperationException("TODO: plus");
    }

    /** The given percentage, rounded half to even. */
    public Money percent(String percent) {
        throw new UnsupportedOperationException("TODO: percent");
    }

    @Override public String toString() { return amount + " " + currency; }
}
