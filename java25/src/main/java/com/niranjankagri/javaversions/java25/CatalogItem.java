package com.niranjankagri.javaversions.java25;

import java.math.BigDecimal;

/** The parent: something the shop sells. It counts how many were created, to show the check ran first. */
public class CatalogItem {

    private static int created;

    private final String name;
    private final BigDecimal price;

    CatalogItem(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
        created++;
    }

    public String name() {
        return name;
    }

    public BigDecimal price() {
        return price;
    }

    /** How many catalog items were constructed so far. */
    public static int created() {
        return created;
    }
}
