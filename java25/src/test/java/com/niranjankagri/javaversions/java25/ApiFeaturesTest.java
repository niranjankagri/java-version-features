package com.niranjankagri.javaversions.java25;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.List;
import java.util.spi.ToolProvider;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class ApiFeaturesTest extends FeatureTest {

    private static final List<BigDecimal> DAILY_SALES = List.of(
            new BigDecimal("100"), new BigDecimal("300"), new BigDecimal("200"), new BigDecimal("500"), new BigDecimal("400"));

    private final SalesStats stats = new SalesStats();

    @Test
    @Since(value = "24", jep = 485)
    @DisplayName("Stream gatherers: fixed windows, running total and sliding average as stream steps")
    void builtInGatherers() {
        assertThat(stats.batches(List.of("O1", "O2", "O3", "O4", "O5"), 2))
                .containsExactly(List.of("O1", "O2"), List.of("O3", "O4"), List.of("O5"));
        assertThat(stats.runningTotal(DAILY_SALES)).extracting(BigDecimal::intValue)
                .containsExactly(100, 400, 600, 1100, 1500);
        assertThat(stats.movingAverage(DAILY_SALES)).extracting(BigDecimal::toPlainString)
                .containsExactly("200.00", "333.33", "366.67");
    }

    @Test
    @Since(value = "24", jep = 485)
    @DisplayName("Stream gatherers: a custom gatherer with state (new record days)")
    void customGatherer() {
        assertThat(stats.newRecords(DAILY_SALES)).extracting(BigDecimal::intValue).containsExactly(100, 300, 500);
    }

    @Test
    @Since(value = "25", jep = 510)
    @DisplayName("Key derivation function API: HKDF matches the RFC 5869 test vector")
    void keyDerivation() throws Exception {
        HexFormat hex = HexFormat.of();
        // RFC 5869, appendix A.1 (test case 1): the published input and the expected output.
        var keys = new CouponKeys(hex.parseHex("0b".repeat(22)), hex.parseHex("000102030405060708090a0b0c"));

        byte[] okm = keys.derive(hex.parseHex("f0f1f2f3f4f5f6f7f8f9"), 42);

        assertThat(hex.formatHex(okm)).isEqualTo(
                "3cb25f25faacd57a90434f64d0362f2a2d2d0a90cf1a5a4c5db02d56ecc4c5bf34007208d5b887185865");
        assertThat(keys.keyFor("DIWALI")).hasSize(64).isEqualTo(keys.keyFor("DIWALI")).isNotEqualTo(keys.keyFor("HOLI"));
    }

    @Test
    @Since(value = "25", jep = 511)
    @DisplayName("Module import declarations: import module java.base replaces the single imports")
    void moduleImport() throws Exception {
        // CouponKeys has no single-type import at all, only "import module java.base;". That it compiled
        // and works is the proof; the source is checked so the line cannot silently disappear.
        String source = Files.readString(Path.of("src/main/java/com/niranjankagri/javaversions/java25/CouponKeys.java"));

        assertThat(source).contains("import module java.base;").doesNotContain("import java.");
        assertThat(new CouponKeys(new byte[16], new byte[16]).keyFor("SALE")).hasSize(64);
    }

    @Test
    @Since(value = "22", jep = 454)
    @DisplayName("Foreign function and memory API: call C's strlen without JNI")
    void foreignFunction() throws Throwable {
        assertThat(NativeStrings.strlen("Keyboard")).isEqualTo(8);
        assertThat(NativeStrings.strlen("₹ 799")).isEqualTo(7); // the rupee sign is 3 bytes in UTF-8
    }

    @Test
    @Since(value = "23", jep = 467)
    @DisplayName("Markdown documentation comments: /// with Markdown, rendered to HTML by javadoc")
    void markdownDocComments(@TempDir Path out) throws Exception {
        ToolProvider javadoc = ToolProvider.findFirst("javadoc").orElseThrow();

        int exit = javadoc.run(System.out, System.err, "-quiet", "-d", out.toString(),
                "src/main/java/com/niranjankagri/javaversions/java25/Receipt.java");

        assertThat(exit).isZero();
        String html = Files.readString(out.resolve("com/niranjankagri/javaversions/java25/Receipt.html"));
        assertThat(html).contains("<strong>fixed format</strong>").contains("<code>///</code>");
    }
}
