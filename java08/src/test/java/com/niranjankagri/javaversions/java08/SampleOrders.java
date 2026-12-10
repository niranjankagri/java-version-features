package com.niranjankagri.javaversions.java08;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/** Test data: one small shop, used by every test of this module. */
final class SampleOrders {

    static final Product KEYBOARD = new Product("Keyboard", "Electronics", new BigDecimal("2499.00"));
    static final Product MOUSE = new Product("Mouse", "Electronics", new BigDecimal("799.00"));
    static final Product NOTEBOOK = new Product("Notebook", "Stationery", new BigDecimal("120.00"));
    static final Product PEN = new Product("Pen", "Stationery", new BigDecimal("30.00"));

    static final Customer ASHA = new Customer("C1", "Asha", "Pune");
    static final Customer BEN = new Customer("C2", "Ben", "Berlin");
    static final Customer CHEN = new Customer("C3", "Chen", null); // no address given

    private SampleOrders() {
    }

    /**
     * Three orders. Totals: O1 = 2499 + 2 x 799 = 4097; O2 = 3 x 120 + 10 x 30 = 660; O3 = 799.
     * Electronics = 2499 + 1598 + 799 = 4896; Stationery = 660.
     */
    static List<Order> orders() {
        return Arrays.asList(
                new Order("O1", ASHA, LocalDate.of(2026, 12, 4),
                        Arrays.asList(new OrderLine(KEYBOARD, 1), new OrderLine(MOUSE, 2))),
                new Order("O2", BEN, LocalDate.of(2026, 12, 5),
                        Arrays.asList(new OrderLine(NOTEBOOK, 3), new OrderLine(PEN, 10))),
                new Order("O3", CHEN, LocalDate.of(2026, 12, 6),
                        Arrays.asList(new OrderLine(MOUSE, 1))));
    }
}
