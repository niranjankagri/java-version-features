package com.niranjankagri.javaversions.java27;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Shop settings that are expensive to load (here: counted, to prove it happens once) and never
 * change afterwards. A lazy constant (preview in Java 27, third round) is computed on first use,
 * then treated by the JVM like a final field, so the JIT can fold it like a real constant.
 * Before: a volatile field with double-checked locking, or a holder class, neither of which the JVM
 * could trust as constant.
 */
public final class ShopSettings {

    private final AtomicInteger loads = new AtomicInteger();

    // Nothing is loaded when ShopSettings is created; only when settings() is first called.
    private final LazyConstant<Map<String, String>> settings = LazyConstant.of(this::load);

    /** The settings; loaded on the first call only, also when many threads ask at once. */
    public Map<String, String> settings() {
        return settings.get();
    }

    /** How often the settings were loaded. */
    public int loads() {
        return loads.get();
    }

    private Map<String, String> load() {
        loads.incrementAndGet();
        var values = new TreeMap<String, String>();
        values.put("currency", "INR");
        values.put("freeShippingFrom", "999");
        return Map.copyOf(values);
    }
}
