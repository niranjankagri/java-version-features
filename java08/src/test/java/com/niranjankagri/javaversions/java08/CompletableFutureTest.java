package com.niranjankagri.javaversions.java08;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class CompletableFutureTest extends FeatureTest {

    private static final long DELAY_MILLIS = 300;

    private final ExecutorService pool = Executors.newFixedThreadPool(2);
    private final StockCheck stockCheck = new StockCheck(stock(), prices(), pool, DELAY_MILLIS);

    @AfterEach
    void stopPool() throws InterruptedException {
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
    }

    @Test
    @Since(value = "8", jep = 155)
    @DisplayName("CompletableFuture: two slow lookups run at the same time and are combined")
    void lookupsOverlap() {
        long start = System.nanoTime();

        String offer = stockCheck.offer("Mouse").join();

        long millis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        assertThat(offer).isEqualTo("12 in stock at 799.00");
        // One after the other would take at least 2 x 300 ms.
        assertThat(millis).isLessThan(2 * DELAY_MILLIS);
    }

    @Test
    @Since(value = "8", jep = 155)
    @DisplayName("CompletableFuture: a failure becomes a fallback value with exceptionally")
    void failureBecomesFallback() {
        assertThat(stockCheck.offer("Laptop").join()).isEqualTo("not sold here");
    }

    private static Map<String, Integer> stock() {
        Map<String, Integer> stock = new HashMap<String, Integer>();
        stock.put("Mouse", 12);
        return stock;
    }

    private static Map<String, BigDecimal> prices() {
        Map<String, BigDecimal> prices = new HashMap<String, BigDecimal>();
        prices.put("Mouse", new BigDecimal("799.00"));
        return prices;
    }
}
