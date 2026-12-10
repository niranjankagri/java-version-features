package com.niranjankagri.javaversions.java08;

import java.math.BigDecimal;
import java.util.Objects;

/** One product in an order, with the quantity bought. */
public final class OrderLine {

    private final Product product;
    private final int quantity;

    public OrderLine(Product product, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity must be at least 1, was " + quantity);
        }
        this.product = Objects.requireNonNull(product, "product");
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    /** Price times quantity. */
    public BigDecimal total() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
