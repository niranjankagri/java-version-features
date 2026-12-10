package com.niranjankagri.javaversions.java17;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * The same product as in the java08 module, as a record (Java 16): the compiler writes the
 * constructor, accessors, equals, hashCode and toString. The compact constructor below only holds
 * the checks.
 */
public record Product(String name, String category, BigDecimal price) {

    public Product {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(price, "price");
        if (price.signum() < 0) {
            throw new IllegalArgumentException("price must not be negative: " + price);
        }
    }
}
