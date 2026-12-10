package com.niranjankagri.javaversions.java08;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * A product in the shop. Before records (Java 16) an immutable value needs all of this by hand:
 * final fields, a constructor, getters, equals, hashCode and toString. Compare with the one-line
 * record in the java17 module.
 */
public final class Product {

    private final String name;
    private final String category;
    private final BigDecimal price;

    public Product(String name, String category, BigDecimal price) {
        this.name = Objects.requireNonNull(name, "name");
        this.category = Objects.requireNonNull(category, "category");
        this.price = Objects.requireNonNull(price, "price");
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Product)) {
            return false;
        }
        Product that = (Product) other; // the cast that pattern matching (Java 16) removes
        return name.equals(that.name) && category.equals(that.category) && price.compareTo(that.price) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, category, price.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return "Product[" + name + ", " + category + ", " + price + "]";
    }
}
