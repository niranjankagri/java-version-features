package com.niranjankagri.javaversions.java17;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class PatternAndSwitchTest extends FeatureTest {

    private static final BigDecimal THOUSAND = new BigDecimal("1000.00");

    private final PaymentFees fees = new PaymentFees();

    @Test
    @Since(value = "16", jep = 394)
    @DisplayName("Pattern matching for instanceof: test and cast in one step")
    void instanceofPatterns() {
        assertThat(fees.feeFor(new Payment.Card(THOUSAND, Payment.Network.VISA, "4242"))).isEqualByComparingTo("18.00");
        assertThat(fees.feeFor(new Payment.Upi(THOUSAND, "asha@okbank"))).isEqualByComparingTo("0.00");
        assertThat(fees.feeFor(new Payment.Wallet(THOUSAND, "PayNow", new BigDecimal("20.00"))))
                .isEqualByComparingTo("35.00"); // 1.5% = 15 + the 20 cashback the shop pays
        assertThat(fees.feeFor(new Payment.CashOnDelivery(THOUSAND))).isEqualByComparingTo("40.00");
    }

    @ParameterizedTest
    @CsvSource({"RUPAY, 0", "VISA, 1.8", "MASTERCARD, 1.8", "AMEX, 3.0"})
    @Since(value = "14", jep = 361)
    @DisplayName("Switch expressions: arrows, several labels per case, yield, no fall-through")
    void switchExpressions(Payment.Network network, BigDecimal percent) {
        assertThat(fees.cardPercent(network)).isEqualByComparingTo(percent);
    }
}
