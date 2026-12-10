package com.niranjankagri.javaversions.java17;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Arrays;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class RecordAndSealedTest extends FeatureTest {

    @Test
    @Since(value = "16", jep = 395)
    @DisplayName("Records: equals, hashCode, toString and accessors written by the compiler")
    void recordsGenerateTheBoilerplate() {
        var mouse = new Product("Mouse", "Electronics", new BigDecimal("799.00"));
        var sameMouse = new Product("Mouse", "Electronics", new BigDecimal("799.00"));

        assertThat(mouse).isEqualTo(sameMouse).hasSameHashCodeAs(sameMouse);
        assertThat(mouse.price()).isEqualByComparingTo("799.00");
        assertThat(mouse).hasToString("Product[name=Mouse, category=Electronics, price=799.00]");
        assertThat(Product.class.isRecord()).isTrue();
    }

    @Test
    @Since(value = "16", jep = 395)
    @DisplayName("Records: a compact constructor keeps the validation")
    void compactConstructorValidates() {
        assertThatThrownBy(() -> new Product("Mouse", "Electronics", new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be negative");
    }

    @Test
    @Since(value = "17", jep = 409)
    @DisplayName("Sealed interfaces: the permitted implementations are fixed and visible at runtime")
    void sealedInterface() {
        assertThat(Payment.class.isSealed()).isTrue();
        assertThat(Arrays.stream(Payment.class.getPermittedSubclasses()).map(Class::getSimpleName))
                .containsExactly("Card", "Upi", "Wallet", "CashOnDelivery");
    }
}
