package com.niranjankagri.javaversions.java11;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class LocalVariableTypeTest extends FeatureTest {

    @Test
    @Since(value = "10", jep = 286)
    @DisplayName("var: the compiler infers the type of a local variable; it is still static typing")
    void varInfersTheType() {
        var stockByProduct = new HashMap<String, List<Integer>>(); // instead of repeating the long type
        stockByProduct.put("Mouse", List.of(4, 8));

        for (var entry : stockByProduct.entrySet()) {
            var total = entry.getValue().stream().mapToInt(Integer::intValue).sum();
            assertThat(total).isEqualTo(12);
        }
        // The inferred type is HashMap<String, List<Integer>>, fixed at compile time.
        Map<String, List<Integer>> sameType = stockByProduct;
        assertThat(sameType).containsKey("Mouse");
    }

    @Test
    @Since(value = "11", jep = 323)
    @DisplayName("var in lambda parameters: allows modifiers and annotations on implicitly typed parameters")
    void varInLambdaParameters() {
        // Without var, a modifier such as final would force writing the full type of both parameters.
        BinaryOperator<BigDecimal> add = (final var a, final var b) -> a.add(b);

        assertThat(add.apply(new BigDecimal("2499.00"), new BigDecimal("799.00"))).isEqualByComparingTo("3298.00");
    }
}
