package com.niranjankagri.javaversions.java17;

import java.math.BigDecimal;

/**
 * How a customer pays. Sealed (Java 17): only the four records below may implement it, so code that
 * handles "every kind of payment" can be checked for completeness, and no other module can add a
 * fifth kind the fee rules do not know.
 */
public sealed interface Payment permits Payment.Card, Payment.Upi, Payment.Wallet, Payment.CashOnDelivery {

    /** The amount paid. */
    BigDecimal amount();

    /** Card networks charge different fees. */
    enum Network { VISA, MASTERCARD, RUPAY, AMEX }

    /** A debit or credit card. */
    record Card(BigDecimal amount, Network network, String lastFourDigits) implements Payment {
    }

    /** A UPI transfer, identified by the payer's virtual payment address. */
    record Upi(BigDecimal amount, String vpa) implements Payment {
    }

    /** A wallet payment; the wallet may give cashback. */
    record Wallet(BigDecimal amount, String provider, BigDecimal cashback) implements Payment {
    }

    /** Pay the courier on delivery. */
    record CashOnDelivery(BigDecimal amount) implements Payment {
    }
}
