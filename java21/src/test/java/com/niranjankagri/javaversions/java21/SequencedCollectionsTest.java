package com.niranjankagri.javaversions.java21;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class SequencedCollectionsTest extends FeatureTest {

    @Test
    @Since(value = "21", jep = 431)
    @DisplayName("Sequenced collections: addFirst, removeLast and reversed on a LinkedHashSet")
    void sequencedSet() {
        var recent = new RecentlyViewed(3);
        List.of("Mouse", "Pen", "Keyboard", "Mouse", "Notebook").forEach(recent::viewed);

        assertThat(recent.newestFirst()).containsExactly("Notebook", "Mouse", "Keyboard"); // Pen dropped
        assertThat(recent.oldestFirst()).containsExactly("Keyboard", "Mouse", "Notebook");
        assertThat(recent.newest()).isEqualTo("Notebook");
    }

    @Test
    @Since(value = "21", jep = 431)
    @DisplayName("Sequenced collections: getFirst and getLast on a List, firstEntry on a LinkedHashMap")
    void firstAndLast() {
        var prices = new ArrayList<>(List.of(30, 120, 799));
        var stockByProduct = new LinkedHashMap<String, Integer>();
        stockByProduct.put("Mouse", 12);
        stockByProduct.put("Pen", 300);
        stockByProduct.putFirst("Keyboard", 4);

        // Before Java 21: prices.get(prices.size() - 1), and iterate a LinkedHashMap to find its first entry.
        assertThat(prices.getFirst()).isEqualTo(30);
        assertThat(prices.getLast()).isEqualTo(799);
        assertThat(stockByProduct.firstEntry()).isEqualTo(Map.entry("Keyboard", 4));
        assertThat(stockByProduct.sequencedKeySet().reversed()).containsExactly("Pen", "Mouse", "Keyboard");
    }
}
