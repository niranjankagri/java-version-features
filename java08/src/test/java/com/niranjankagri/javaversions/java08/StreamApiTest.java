package com.niranjankagri.javaversions.java08;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.math.BigDecimal;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class StreamApiTest extends FeatureTest {

    private final OrderReports reports = new OrderReports(SampleOrders.orders());

    @Test
    @Since(value = "8", jep = 107)
    @DisplayName("Stream API: group and sum with collectors (revenue per category)")
    void groupingAndReducing() {
        assertThat(reports.revenueByCategory()).containsExactly(
                entry("Electronics", new BigDecimal("4896.00")),
                entry("Stationery", new BigDecimal("660.00")));
    }

    @Test
    @Since(value = "8", jep = 107)
    @DisplayName("Stream API: sort, limit and map (top customers)")
    void sortLimitMap() {
        assertThat(reports.topCustomers(2)).containsExactly("Asha", "Chen"); // 4097, then 799 > 660
    }

    @Test
    @Since(value = "8", jep = 107)
    @DisplayName("Stream API: flatMap and max over nested lists")
    void flatMapAndMax() {
        assertThat(reports.biggestLine()).hasValueSatisfying(
                line -> assertThat(line.getProduct()).isEqualTo(SampleOrders.KEYBOARD));
    }

    @Test
    @Since(value = "8", jep = 107)
    @DisplayName("Stream API: primitive and parallel streams give the same sum")
    void primitiveAndParallelStreams() {
        long sequential = IntStream.rangeClosed(1, 100_000).asLongStream().sum();
        long parallel = IntStream.rangeClosed(1, 100_000).parallel().asLongStream().sum();

        assertThat(parallel).isEqualTo(sequential).isEqualTo(5_000_050_000L);
    }
}
