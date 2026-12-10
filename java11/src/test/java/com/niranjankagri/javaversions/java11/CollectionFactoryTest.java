package com.niranjankagri.javaversions.java11;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class CollectionFactoryTest extends FeatureTest {

    @Test
    @Since(value = "9", jep = 269)
    @DisplayName("Collection factories: List.of, Set.of and Map.of make unmodifiable collections")
    void factoriesAreUnmodifiable() {
        List<String> categories = List.of("Electronics", "Stationery");
        Map<String, Integer> stock = Map.of("Mouse", 12, "Pen", 300);

        assertThatThrownBy(() -> categories.add("Toys")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> stock.put("Ink", 5)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @Since(value = "9", jep = 269)
    @DisplayName("Collection factories: no nulls, no duplicate Set elements or Map keys")
    void factoriesRejectNullsAndDuplicates() {
        assertThatThrownBy(() -> List.of("Mouse", null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> Set.of("Mouse", "Mouse")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Map.of("Mouse", 1, "Mouse", 2)).isInstanceOf(IllegalArgumentException.class);
        // Iteration order of Set.of / Map.of is deliberately not fixed: it can change from JVM run to run.
    }

    @Test
    @Since("10")
    @DisplayName("List.copyOf: an unmodifiable copy that later changes to the source do not reach")
    void copyOf() {
        var source = new ArrayList<>(List.of("Mouse"));
        var copy = List.copyOf(source);
        source.add("Pen");

        assertThat(copy).containsExactly("Mouse");
        assertThat(List.copyOf(copy)).isSameAs(copy); // copying an unmodifiable list costs nothing
    }
}
