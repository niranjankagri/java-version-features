package com.niranjankagri.javaversions.java08;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Asks two slow services at the same time with CompletableFuture (Java 8) and combines the answers.
 * A plain Future could only block on get(); a CompletableFuture can be chained and combined.
 */
public final class StockCheck {

    private final Map<String, Integer> stock;
    private final Map<String, BigDecimal> prices;
    private final Executor executor;
    private final long delayMillis;

    /**
     * @param stock       units in stock per product name (the "stock service")
     * @param prices      current price per product name (the "price service")
     * @param executor    where the two lookups run
     * @param delayMillis how slow each service is, to show that the lookups overlap
     */
    public StockCheck(Map<String, Integer> stock, Map<String, BigDecimal> prices, Executor executor,
                      long delayMillis) {
        this.stock = Objects.requireNonNull(stock, "stock");
        this.prices = Objects.requireNonNull(prices, "prices");
        this.executor = Objects.requireNonNull(executor, "executor");
        this.delayMillis = delayMillis;
    }

    /** "<units> in stock at <price>", or "not sold here" when either service does not know the product. */
    public CompletableFuture<String> offer(String product) {
        CompletableFuture<Integer> units = CompletableFuture.supplyAsync(() -> slow(stock.get(product)), executor);
        CompletableFuture<BigDecimal> price = CompletableFuture.supplyAsync(() -> slow(prices.get(product)), executor);
        return units.thenCombine(price, (u, p) -> {
            if (u == null || p == null) {
                throw new IllegalArgumentException("unknown product " + product);
            }
            return u + " in stock at " + p;
        }).exceptionally(failure -> "not sold here");
    }

    private <T> T slow(T value) {
        try {
            Thread.sleep(delayMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return value;
    }
}
