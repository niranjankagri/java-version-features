package com.niranjankagri.javaversions.java21;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The fee rules of the java17 module, now as one switch over the sealed type (Java 21): record
 * patterns take each payment apart, guards ({@code when}) handle special cases, and because Payment is
 * sealed the compiler knows the switch covers every case, so there is no default branch. Adding a fifth
 * payment type makes this class fail to compile until the new type has a fee.
 */
public final class PaymentFees {

    private static final BigDecimal COD_HANDLING = new BigDecimal("40.00");

    /** The fee in rupees, to two decimals. */
    public BigDecimal feeFor(Payment payment) {
        return switch (payment) {
            case Payment.Card(var amount, var network, var lastFour) when network == Payment.Network.RUPAY ->
                    zero();
            case Payment.Card(var amount, var network, var lastFour) when network == Payment.Network.AMEX ->
                    percent(amount, "3.0");
            case Payment.Card card -> percent(card.amount(), "1.8");
            case Payment.Upi upi -> zero();
            case Payment.Wallet(var amount, var provider, var cashback) when cashback.signum() > 0 ->
                    percent(amount, "1.5").add(cashback);
            case Payment.Wallet(var amount, var provider, var cashback) -> percent(amount, "1.5");
            case Payment.CashOnDelivery cod -> COD_HANDLING;
        };
    }

    /** A short text for the receipt; nested record patterns reach into the card's fields directly. */
    public String receiptLine(Payment payment) {
        return switch (payment) {
            case Payment.Card(var amount, var network, var lastFour) -> network + " card ending " + lastFour;
            case Payment.Upi(var amount, var vpa) -> "UPI from " + vpa;
            case Payment.Wallet(var amount, var provider, var cashback) -> provider + " wallet";
            case Payment.CashOnDelivery cod -> "cash on delivery";
        };
    }

    /** A switch on any object with type patterns and a null case (before Java 21, null always threw). */
    public String describe(Object value) {
        return switch (value) {
            case null -> "nothing";
            case Integer quantity when quantity > 100 -> "bulk quantity " + quantity;
            case Integer quantity -> "quantity " + quantity;
            case String code -> "coupon " + code;
            case Payment payment -> receiptLine(payment);
            default -> "unknown " + value.getClass().getSimpleName();
        };
    }

    private static BigDecimal zero() {
        return BigDecimal.ZERO.setScale(2);
    }

    private static BigDecimal percent(BigDecimal amount, String percent) {
        return amount.multiply(new BigDecimal(percent)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
