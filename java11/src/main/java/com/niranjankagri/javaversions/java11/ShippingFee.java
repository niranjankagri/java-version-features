package com.niranjankagri.javaversions.java11;

import java.math.BigDecimal;

/**
 * The shipping fee for an order value. Two default methods share a rounding rule through a private
 * interface method (Java 9): before that, shared code in an interface had to be a public default
 * method that every implementation exposed.
 */
public interface ShippingFee {

    /** Orders at or above this value ship free. */
    BigDecimal freeFrom();

    /** The flat fee below {@link #freeFrom()}. */
    BigDecimal flatFee();

    /** The fee for an order of this value, rounded to whole rupees. */
    default BigDecimal feeFor(BigDecimal orderValue) {
        return wholeRupees(orderValue.compareTo(freeFrom()) >= 0 ? BigDecimal.ZERO : flatFee());
    }

    /** Express costs double, also rounded to whole rupees. */
    default BigDecimal expressFeeFor(BigDecimal orderValue) {
        return wholeRupees(feeFor(orderValue).multiply(BigDecimal.valueOf(2)).max(flatFee()));
    }

    private BigDecimal wholeRupees(BigDecimal amount) {
        return amount.setScale(0, java.math.RoundingMode.HALF_UP);
    }
}
