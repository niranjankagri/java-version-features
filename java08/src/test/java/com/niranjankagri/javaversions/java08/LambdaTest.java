package com.niranjankagri.javaversions.java08;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class LambdaTest extends FeatureTest {

    private static final BigDecimal PRICE = new BigDecimal("1000.00");

    @Test
    @Since(value = "8", jep = 126)
    @DisplayName("Lambda expressions: a price rule in one line instead of an anonymous class")
    void lambdaReplacesAnonymousClass() {
        // Before Java 8: the only way to pass behaviour was an anonymous class.
        PriceRule oldStyle = new PriceRule() {
            @Override
            public BigDecimal apply(BigDecimal price) {
                return price.subtract(new BigDecimal("100"));
            }
        };
        PriceRule lambda = price -> price.subtract(new BigDecimal("100"));

        assertThat(lambda.apply(PRICE)).isEqualByComparingTo(oldStyle.apply(PRICE)).isEqualByComparingTo("900");
    }

    @Test
    @Since(value = "8", jep = 126)
    @DisplayName("Method references: pass an existing method where a lambda is expected")
    void methodReferences() {
        List<String> names = new ArrayList<String>(Arrays.asList("Chen", "asha", "Ben"));

        names.sort(String::compareToIgnoreCase); // same as (a, b) -> a.compareToIgnoreCase(b)

        assertThat(names).containsExactly("asha", "Ben", "Chen");
    }

    @Test
    @Since(value = "8", jep = 126)
    @DisplayName("Default and static interface methods: rules combine with andThen")
    void defaultAndStaticInterfaceMethods() {
        PriceRule festiveSale = PriceRule.percentOff(10).andThen(PriceRule.amountOff(new BigDecimal("50")));

        assertThat(festiveSale.apply(PRICE)).isEqualByComparingTo("850.00"); // 1000 - 10% = 900, - 50
        assertThat(PriceRule.none().apply(PRICE)).isEqualByComparingTo(PRICE);
    }

    @Test
    @Since(value = "8", jep = 126)
    @DisplayName("Comparator factories: sort by a key, then by another, in one expression")
    void comparatorFactories() {
        List<Product> products = new ArrayList<Product>(Arrays.asList(
                SampleOrders.PEN, SampleOrders.KEYBOARD, SampleOrders.NOTEBOOK, SampleOrders.MOUSE));

        Collections.sort(products, Comparator.comparing(Product::getCategory)
                .thenComparing(Product::getPrice, Comparator.reverseOrder()));

        assertThat(products).containsExactly(
                SampleOrders.KEYBOARD, SampleOrders.MOUSE, SampleOrders.NOTEBOOK, SampleOrders.PEN);
    }
}
