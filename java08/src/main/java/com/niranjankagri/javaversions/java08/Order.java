package com.niranjankagri.javaversions.java08;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** An order: who bought what, and when. */
public final class Order {

    private final String id;
    private final Customer customer;
    private final LocalDate placedOn;
    private final List<OrderLine> lines;

    public Order(String id, Customer customer, LocalDate placedOn, List<OrderLine> lines) {
        this.id = Objects.requireNonNull(id, "id");
        this.customer = Objects.requireNonNull(customer, "customer");
        this.placedOn = Objects.requireNonNull(placedOn, "placedOn");
        // A defensive copy, then a read-only view: Java 8 has no List.copyOf (that came in Java 10).
        this.lines = Collections.unmodifiableList(new ArrayList<OrderLine>(lines));
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public LocalDate getPlacedOn() {
        return placedOn;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    /** Sum of all lines: map each line to its total, then reduce with addition. */
    public BigDecimal total() {
        return lines.stream().map(OrderLine::total).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
