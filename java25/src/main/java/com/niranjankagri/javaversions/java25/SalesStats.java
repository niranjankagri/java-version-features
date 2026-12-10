package com.niranjankagri.javaversions.java25;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Gatherer;
import java.util.stream.Gatherers;

/**
 * Daily sales figures with stream gatherers (Java 24). A gatherer is a custom intermediate operation:
 * before Java 24 a stream could filter, map and sort, but "batches of 3", "running total" or "moving
 * average" needed a loop or a collector that ends the stream.
 */
public final class SalesStats {

    /** The orders grouped into delivery batches of {@code size}; the last batch may be smaller. */
    public List<List<String>> batches(List<String> orderIds, int size) {
        return orderIds.stream().gather(Gatherers.windowFixed(size)).toList();
    }

    /** Running total of the daily sales: day 1, day 1+2, day 1+2+3, ... */
    public List<BigDecimal> runningTotal(List<BigDecimal> dailySales) {
        return dailySales.stream()
                .gather(Gatherers.scan(() -> BigDecimal.ZERO, BigDecimal::add))
                .toList();
    }

    /** Average of each 3-day window, to two decimals. */
    public List<BigDecimal> movingAverage(List<BigDecimal> dailySales) {
        return dailySales.stream()
                .gather(Gatherers.windowSliding(3))
                .map(window -> window.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(window.size()), 2, RoundingMode.HALF_UP))
                .toList();
    }

    /** The days whose sales beat every day before them; a home-made gatherer that keeps state. */
    public List<BigDecimal> newRecords(List<BigDecimal> dailySales) {
        return dailySales.stream().gather(newRecord()).toList();
    }

    private static Gatherer<BigDecimal, ?, BigDecimal> newRecord() {
        // State: the best value so far (a one-element array, created once per stream).
        return Gatherer.ofSequential(
                () -> new BigDecimal[1],
                Gatherer.Integrator.ofGreedy((best, sale, downstream) -> {
                    if (best[0] == null || sale.compareTo(best[0]) > 0) {
                        best[0] = sale;
                        return downstream.push(sale);
                    }
                    return true; // not a record: push nothing, keep going
                }));
    }
}
