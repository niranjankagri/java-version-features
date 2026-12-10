package com.niranjankagri.javaversions.java08;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Questions about a list of orders, each answered with one stream pipeline instead of a loop with
 * temporary collections.
 */
public final class OrderReports {

    private final List<Order> orders;

    public OrderReports(List<Order> orders) {
        this.orders = Objects.requireNonNull(orders, "orders");
    }

    /** Revenue per product category, categories in alphabetical order (a TreeMap). */
    public Map<String, BigDecimal> revenueByCategory() {
        return orders.stream()
                .flatMap(order -> order.getLines().stream())
                .collect(Collectors.groupingBy(
                        line -> line.getProduct().getCategory(),
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, OrderLine::total, BigDecimal::add)));
    }

    /** Names of the {@code count} customers who spent the most, biggest first. */
    public List<String> topCustomers(int count) {
        Map<Customer, BigDecimal> spent = orders.stream()
                .collect(Collectors.groupingBy(Order::getCustomer,
                        Collectors.reducing(BigDecimal.ZERO, Order::total, BigDecimal::add)));
        return spent.entrySet().stream()
                .sorted(Map.Entry.<Customer, BigDecimal>comparingByValue().reversed()
                        .thenComparing(entry -> entry.getKey().getName()))
                .limit(count)
                .map(entry -> entry.getKey().getName())
                .collect(Collectors.toList());
    }

    /** The order with this id, or an empty Optional: no null for the caller to forget. */
    public Optional<Order> find(String orderId) {
        return orders.stream().filter(order -> order.getId().equals(orderId)).findFirst();
    }

    /**
     * Where to ship an order: Optional chains through "order may not exist" and "city may be missing"
     * without a single null check.
     */
    public String shippingCity(String orderId) {
        return find(orderId)
                .map(Order::getCustomer)
                .flatMap(Customer::getCity)
                .orElse("unknown");
    }

    /** The most expensive order line over all orders, if there is any order. */
    public Optional<OrderLine> biggestLine() {
        return orders.stream()
                .flatMap(order -> order.getLines().stream())
                .max(Comparator.comparing(OrderLine::total));
    }
}
