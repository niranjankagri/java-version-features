package com.niranjankagri.javaversions.java08;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A rule that changes a price, such as a discount. One abstract method makes it a functional
 * interface, so a lambda or a method reference can be a PriceRule. Before Java 8 every rule was an
 * anonymous class of five or more lines.
 */
@FunctionalInterface
public interface PriceRule {

    /** The new price. */
    BigDecimal apply(BigDecimal price);

    /**
     * A default method (Java 8): interfaces can now ship behaviour, so adding {@code andThen} did not
     * break any class that already implemented PriceRule.
     */
    default PriceRule andThen(PriceRule next) {
        return price -> next.apply(apply(price));
    }

    /** No change. A static method in an interface is also new in Java 8. */
    static PriceRule none() {
        return price -> price;
    }

    /** Takes {@code percent} off, rounded to cents. */
    static PriceRule percentOff(int percent) {
        BigDecimal factor = BigDecimal.valueOf(100 - percent).divide(BigDecimal.valueOf(100));
        return price -> price.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    /** Takes a fixed amount off, never below zero. */
    static PriceRule amountOff(BigDecimal amount) {
        return price -> price.subtract(amount).max(BigDecimal.ZERO);
    }
}
