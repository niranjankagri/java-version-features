package com.niranjankagri.javaversions.java11;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class StringAndOptionalTest extends FeatureTest {

    private final PriceListParser parser = new PriceListParser();

    @Test
    @Since("11")
    @DisplayName("String: lines, strip and isBlank read a messy pasted price list")
    void stringMethods() {
        //   is an em space: trim() keeps it, strip() removes it. \r\n and \n lines mixed.
        String pasted = "# price list\r\n Mouse ; 799.00\n\n   \nPen;30.00\r\nMouse;749.00\n";

        assertThat(parser.parse(pasted)).containsExactly(
                entry("Mouse", new BigDecimal("749.00")), entry("Pen", new BigDecimal("30.00")));
        assertThat(" Pen".trim()).isEqualTo(" Pen");
    }

    @Test
    @Since("11")
    @DisplayName("String.repeat: build a ruler line without a loop")
    void repeat() {
        String table = parser.format(parser.parse("Pen;30.00"));

        assertThat(table.lines()).containsExactly("Product      Price", "------------------", "Pen          30.00");
    }

    @Test
    @Since("9")
    @DisplayName("Optional: ifPresentOrElse, or and stream (Java 9), orElseThrow (10), isEmpty (11)")
    void optionalAdditions() {
        List<String> log = new ArrayList<>();
        Optional<String> none = Optional.empty();

        none.ifPresentOrElse(log::add, () -> log.add("no coupon"));
        String coupon = none.or(() -> Optional.of("WELCOME10")).orElseThrow();
        List<String> codes = Stream.of(Optional.of("A"), none, Optional.of("B"))
                .flatMap(Optional::stream).collect(Collectors.toList());

        assertThat(log).containsExactly("no coupon");
        assertThat(coupon).isEqualTo("WELCOME10");
        assertThat(codes).containsExactly("A", "B");
        assertThat(none.isEmpty()).isTrue();
    }

    @Test
    @Since("9")
    @DisplayName("Stream: takeWhile, dropWhile and iterate with a stop condition")
    void streamAdditions() {
        List<Integer> sortedPrices = List.of(30, 120, 799, 2499);

        assertThat(sortedPrices.stream().takeWhile(price -> price < 500)).containsExactly(30, 120);
        assertThat(sortedPrices.stream().dropWhile(price -> price < 500)).containsExactly(799, 2499);
        assertThat(Stream.iterate(1, n -> n <= 1000, n -> n * 10)).containsExactly(1, 10, 100, 1000);
    }
}
