package com.niranjankagri.javaversions.java21;

import java.math.BigDecimal;

/** The sealed payment type from the java17 module; here a switch can take it apart. */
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
