package com.niranjankagri.javaversions.java17;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The JSON sent to the mail service when an order is placed, written as a text block (Java 15): the
 * JSON reads as JSON, without "\n" + quotes on every line. The indentation common to all lines is
 * removed by the compiler.
 */
public final class OrderConfirmation {

    private static final String TEMPLATE = """
            {
              "orderId": "%s",
              "items": [%s],
              "total": %s
            }
            """;

    /** The confirmation JSON for an order of these products. */
    public String json(String orderId, List<Product> products) {
        String items = products.stream()
                .map(product -> "\"" + product.name() + "\"")
                .collect(Collectors.joining(", "));
        BigDecimal total = products.stream().map(Product::price).reduce(BigDecimal.ZERO, BigDecimal::add);
        return TEMPLATE.formatted(orderId, items, total); // String.formatted: Java 15
    }

    /** Product names, as an unmodifiable list with Stream.toList (Java 16). */
    public List<String> names(List<Product> products) {
        return products.stream().map(Product::name).toList();
    }
}
