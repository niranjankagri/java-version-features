package com.niranjankagri.javaversions.java08;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class OptionalTest extends FeatureTest {

    private final OrderReports reports = new OrderReports(SampleOrders.orders());

    @Test
    @Since("8")
    @DisplayName("Optional: a missing value is part of the return type, not a null")
    void missingValueIsExplicit() {
        assertThat(reports.find("O2")).isPresent();
        assertThat(reports.find("O99")).isEmpty();
        assertThatThrownBy(() -> reports.find("O99").get()).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @Since("8")
    @DisplayName("Optional: map and flatMap chain through values that may be missing")
    void chainingWithoutNullChecks() {
        assertThat(reports.shippingCity("O1")).isEqualTo("Pune");
        assertThat(reports.shippingCity("O3")).isEqualTo("unknown"); // the customer has no city
        assertThat(reports.shippingCity("O99")).isEqualTo("unknown"); // there is no such order
    }
}
