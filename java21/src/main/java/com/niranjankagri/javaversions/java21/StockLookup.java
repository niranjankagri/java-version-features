package com.niranjankagri.javaversions.java21;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Checks the stock of many products against a slow warehouse service, one virtual thread per product
 * (Java 21). Virtual threads are cheap: while one waits (sleep, I/O, a lock), its carrier thread
 * runs another, so ten thousand waiting tasks need only a few platform threads.
 */
public final class StockLookup {

    private final Duration serviceDelay;

    public StockLookup(Duration serviceDelay) {
        this.serviceDelay = serviceDelay;
    }

    /** How many of the products are in stock; every lookup runs in its own virtual thread. */
    public long countInStock(List<String> products) throws InterruptedException, ExecutionException {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) { // ExecutorService is AutoCloseable since 19
            List<Future<Boolean>> answers = products.stream()
                    .map(product -> executor.submit(() -> inStock(product)))
                    .toList();
            long count = 0;
            for (Future<Boolean> answer : answers) {
                if (answer.get()) {
                    count++;
                }
            }
            return count;
        }
    }

    // The "warehouse service": slow, and says every product with an even name length is in stock.
    private boolean inStock(String product) throws InterruptedException {
        Thread.sleep(serviceDelay); // blocking is fine in a virtual thread: it unmounts while it waits
        return product.length() % 2 == 0;
    }
}
