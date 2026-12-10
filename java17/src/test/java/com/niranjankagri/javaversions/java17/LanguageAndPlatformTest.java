package com.niranjankagri.javaversions.java17;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.InaccessibleObjectException;
import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class LanguageAndPlatformTest extends FeatureTest {

    private static final List<Product> CART = List.of(
            new Product("Keyboard", "Electronics", new BigDecimal("2499.00")),
            new Product("Pen", "Stationery", new BigDecimal("30.00")));

    private final OrderConfirmation confirmation = new OrderConfirmation();

    @Test
    @Since(value = "15", jep = 378)
    @DisplayName("Text blocks: multi-line JSON without escapes, common indentation removed")
    void textBlocks() {
        assertThat(confirmation.json("O7", CART)).isEqualTo(
                "{\n  \"orderId\": \"O7\",\n  \"items\": [\"Keyboard\", \"Pen\"],\n  \"total\": 2529.00\n}\n");
    }

    @Test
    @Since("16")
    @DisplayName("Stream.toList: an unmodifiable list without a collector")
    void streamToList() {
        List<String> names = confirmation.names(CART);

        assertThat(names).containsExactly("Keyboard", "Pen");
        assertThatThrownBy(() -> names.add("Ink")).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @Since(value = "14", jep = 358)
    @DisplayName("Helpful NullPointerExceptions: the message names what was null")
    void helpfulNullPointerExceptions() {
        Product[] shelf = new Product[1]; // an empty slot

        assertThatThrownBy(() -> shelf[0].price())
                // Before Java 14 the message was just null. Local names show because Maven compiles with -g.
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Cannot invoke")
                .hasMessageContaining("Product.price()")
                .hasMessageContaining("because \"shelf[0]\" is null");
    }

    @Test
    @Since(value = "17", jep = 403)
    @DisplayName("Strong encapsulation: reflection can no longer open JDK internals")
    void strongEncapsulation() throws NoSuchFieldException {
        var stringBytes = String.class.getDeclaredField("value");

        // Java 9 to 15 only warned ("illegal reflective access"); Java 16 denied by default; 17 has no switch left.
        assertThatThrownBy(() -> stringBytes.setAccessible(true)).isInstanceOf(InaccessibleObjectException.class);
    }
}
