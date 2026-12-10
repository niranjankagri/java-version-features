package com.niranjankagri.javaversions.java21;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class PatternMatchingTest extends FeatureTest {

    private static final BigDecimal THOUSAND = new BigDecimal("1000.00");

    private final PaymentFees fees = new PaymentFees();

    @Test
    @Since(value = "21", jep = 441)
    @DisplayName("Pattern matching for switch: one exhaustive switch over a sealed type, with guards")
    void switchOverSealedType() {
        assertThat(fees.feeFor(new Payment.Card(THOUSAND, Payment.Network.RUPAY, "1111"))).isEqualByComparingTo("0.00");
        assertThat(fees.feeFor(new Payment.Card(THOUSAND, Payment.Network.AMEX, "2222"))).isEqualByComparingTo("30.00");
        assertThat(fees.feeFor(new Payment.Card(THOUSAND, Payment.Network.VISA, "4242"))).isEqualByComparingTo("18.00");
        assertThat(fees.feeFor(new Payment.Upi(THOUSAND, "asha@okbank"))).isEqualByComparingTo("0.00");
        assertThat(fees.feeFor(new Payment.Wallet(THOUSAND, "PayNow", new BigDecimal("20.00")))).isEqualByComparingTo("35.00");
        assertThat(fees.feeFor(new Payment.Wallet(THOUSAND, "PayNow", BigDecimal.ZERO))).isEqualByComparingTo("15.00");
        assertThat(fees.feeFor(new Payment.CashOnDelivery(THOUSAND))).isEqualByComparingTo("40.00");
    }

    @Test
    @Since(value = "21", jep = 440)
    @DisplayName("Record patterns: take a record apart into its fields in the case label")
    void recordPatterns() {
        assertThat(fees.receiptLine(new Payment.Card(THOUSAND, Payment.Network.VISA, "4242")))
                .isEqualTo("VISA card ending 4242");
        assertThat(fees.receiptLine(new Payment.Upi(THOUSAND, "ben@upi"))).isEqualTo("UPI from ben@upi");
    }

    @Test
    @Since(value = "21", jep = 441)
    @DisplayName("Pattern matching for switch: type patterns on any object, and case null")
    void typePatternsAndNull() {
        assertThat(fees.describe(null)).isEqualTo("nothing");
        assertThat(fees.describe(500)).isEqualTo("bulk quantity 500");
        assertThat(fees.describe(3)).isEqualTo("quantity 3");
        assertThat(fees.describe("WELCOME10")).isEqualTo("coupon WELCOME10");
        assertThat(fees.describe(new Payment.CashOnDelivery(THOUSAND))).isEqualTo("cash on delivery");
        assertThat(fees.describe(2.5)).isEqualTo("unknown Double");
    }
}
