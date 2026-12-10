package com.niranjankagri.javaversions.java25;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles an order request. Every log line must carry the request id, but the id is not passed as a
 * parameter through every method: it is a scoped value (Java 25). Unlike a ThreadLocal, it is bound
 * for one call only, cannot be changed by the code it is passed to, and is gone when the call ends,
 * which makes it cheap and safe to share with many virtual threads.
 */
public final class OrderProcessing {

    /** The id of the request being handled; bound by {@link #handle}, read anywhere below it. */
    public static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();

    private final List<String> log = new ArrayList<>();

    /** Handles one order under its request id and returns the log lines it wrote. */
    public List<String> handle(String requestId, String orderId) {
        ScopedValue.where(REQUEST_ID, requestId).run(() -> {
            reserveStock(orderId);
            takePayment(orderId);
        });
        return List.copyOf(log);
    }

    /** True when called outside {@link #handle}: there the value is not bound. */
    public static boolean outsideRequest() {
        return !REQUEST_ID.isBound();
    }

    private void reserveStock(String orderId) {
        write("stock reserved for " + orderId);
    }

    private void takePayment(String orderId) {
        write("payment taken for " + orderId);
    }

    // Deep in the call chain, without a requestId parameter anywhere above it.
    private void write(String message) {
        log.add("[" + REQUEST_ID.get() + "] " + message);
    }
}
