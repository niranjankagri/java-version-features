package com.niranjankagri.javaversions.java17;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * What a payment costs the shop. Java 17 style: pattern matching for instanceof (Java 16) and switch
 * expressions (Java 14). A switch over the sealed Payment type itself needs Java 21; the java21
 * module shows that version.
 */
public final class PaymentFees {

    private static final BigDecimal COD_HANDLING = new BigDecimal("40.00");

    /** The fee in rupees, to two decimals. */
    public BigDecimal feeFor(Payment payment) {
        // instanceof with a pattern: test, cast and name in one step, no separate cast line.
        if (payment instanceof Payment.Card card) {
            return percent(card.amount(), cardPercent(card.network()));
        } else if (payment instanceof Payment.Upi) {
            return BigDecimal.ZERO.setScale(2); // UPI has no merchant fee in India
        } else if (payment instanceof Payment.Wallet wallet && wallet.cashback().signum() > 0) {
            // The pattern variable can be used in the rest of the condition.
            return percent(wallet.amount(), new BigDecimal("1.5")).add(wallet.cashback());
        } else if (payment instanceof Payment.Wallet wallet) {
            return percent(wallet.amount(), new BigDecimal("1.5"));
        } else {
            return COD_HANDLING;
        }
    }

    /**
     * A switch expression: it returns a value, has no fall-through and the compiler checks that every
     * enum constant is covered (no default needed).
     */
    BigDecimal cardPercent(Payment.Network network) {
        return switch (network) {
            case RUPAY -> BigDecimal.ZERO;
            case VISA, MASTERCARD -> new BigDecimal("1.8");
            case AMEX -> {
                BigDecimal base = new BigDecimal("2.5");
                yield base.add(new BigDecimal("0.5")); // a block in a case returns its value with yield
            }
        };
    }

    private static BigDecimal percent(BigDecimal amount, BigDecimal percent) {
        return amount.multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
