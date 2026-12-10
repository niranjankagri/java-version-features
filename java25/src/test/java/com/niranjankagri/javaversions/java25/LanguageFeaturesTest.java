package com.niranjankagri.javaversions.java25;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.JavaProcess;
import com.niranjankagri.javaversions.support.Since;

class LanguageFeaturesTest extends FeatureTest {

    @Test
    @Since(value = "25", jep = 513)
    @DisplayName("Flexible constructor bodies: validate arguments before calling super")
    void validationBeforeSuper() {
        int before = CatalogItem.created();

        assertThatThrownBy(() -> new GiftCard(new BigDecimal("50000"))).isInstanceOf(IllegalArgumentException.class);
        assertThat(CatalogItem.created()).as("the parent constructor never ran").isEqualTo(before);

        var card = new GiftCard(new BigDecimal("500.00"));
        assertThat(card.name()).isEqualTo("Gift card 500");
        assertThat(CatalogItem.created()).isEqualTo(before + 1);
    }

    @Test
    @Since(value = "25", jep = 506)
    @DisplayName("Scoped values: a request id visible deep in the call, without passing it, gone afterwards")
    void scopedValues() {
        var processing = new OrderProcessing();

        assertThat(processing.handle("req-42", "O7"))
                .containsExactly("[req-42] stock reserved for O7", "[req-42] payment taken for O7");
        assertThat(OrderProcessing.outsideRequest()).isTrue();
    }

    @Test
    @Since(value = "22", jep = 456)
    @DisplayName("Unnamed variables: _ for a caught exception and a loop variable that are not used")
    void unnamedVariables() {
        var receipt = new Receipt();

        assertThat(receipt.quantityOrOne(" 3 ")).isEqualTo(3);
        assertThat(receipt.quantityOrOne("three")).isEqualTo(1);
        assertThat(receipt.count(List.of("Mouse", "Pen"))).isEqualTo(2);
    }

    @Test
    @Since(value = "25", jep = 512)
    @DisplayName("Compact source files: void main() with no class around it, started with java File.java")
    void compactSourceFile() throws URISyntaxException {
        File launchDir = new File(getClass().getResource("/launch/DailyReport.java").toURI()).getParentFile();

        JavaProcess.Result result = JavaProcess.run(launchDir, "DailyReport.java");

        assertThat(result.exitCode()).as(result.output()).isZero();
        assertThat(result.output().lines()).containsExactly("Orders: 3", "Total: 5556");
    }

    @Test
    @Since(value = "22", jep = 458)
    @DisplayName("Multi-file source programs: the launcher compiles the other source files it needs")
    void multiFileSourceProgram() throws URISyntaxException {
        File launchDir = new File(getClass().getResource("/launch/DailyReport.java").toURI()).getParentFile();

        // Totals.sum comes from Totals.java next to it; with Java 11's launcher this failed: one file only.
        assertThat(JavaProcess.run(launchDir, "DailyReport.java").output()).contains("Total: 5556");
        assertThat(new File(launchDir, "Totals.class")).as("compiled in memory only").doesNotExist();
    }
}
