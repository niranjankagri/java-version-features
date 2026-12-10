package com.niranjankagri.javaversions.java21;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedSet;

/**
 * The "recently viewed" strip on the shop page: newest first, no duplicates, at most a few items.
 * A LinkedHashSet is a SequencedSet (Java 21), so it has addFirst, getFirst, getLast, removeLast and
 * reversed. Before Java 21 getting the last element of a LinkedHashSet meant iterating to the end.
 */
public final class RecentlyViewed {

    private final SequencedSet<String> products = new LinkedHashSet<>();
    private final int limit;

    public RecentlyViewed(int limit) {
        this.limit = limit;
    }

    /** Puts the product at the front; viewing it again moves it there. Drops the oldest when full. */
    public void viewed(String product) {
        products.addFirst(product); // moves an existing element to the front
        if (products.size() > limit) {
            products.removeLast();
        }
    }

    /** Newest first. */
    public List<String> newestFirst() {
        return List.copyOf(products);
    }

    /** Oldest first, through a reversed view (no copy is made by reversed()). */
    public List<String> oldestFirst() {
        return List.copyOf(products.reversed());
    }

    /** The newest product. */
    public String newest() {
        return products.getFirst();
    }
}
