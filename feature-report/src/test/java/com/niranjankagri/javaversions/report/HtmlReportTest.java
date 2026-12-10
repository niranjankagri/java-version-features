package com.niranjankagri.javaversions.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The report itself: parsing, grouping, ordering and HTML escaping. */
class HtmlReportTest {

    private static final String PINNED_21 =
            "java21\tSynchronized pinning\t24\t491\t\tVirtualThreadTest.pinning\t21.0.13\tPASSED\tpinned, 1053 ms";
    private static final String UNPINNED_25 =
            "java21\tSynchronized pinning\t24\t491\t\tVirtualThreadTest.pinning\t25.0.5\tPASSED\tnot pinned, 225 ms";
    private static final String LAMBDA_8 =
            "java08\tLambda <expressions>\t8\t126\t\tLambdaTest.lambda\t1.8.0_514\tPASSED\t";
    private static final String RECORDS_21 =
            "java21\tRecord patterns\t21\t440\t\tPatternMatchingTest.records\t21.0.13\tPASSED\t";

    @Test
    void parsesALineWithEmptyTrailingColumns() {
        FeatureRun run = FeatureRun.parse(LAMBDA_8);

        assertThat(run.module()).isEqualTo("java08");
        assertThat(run.detail()).isEmpty();
        assertThat(run.runtimeFeature()).isEqualTo(8);
        assertThat(run.moduleVersion()).isEqualTo(8);
    }

    @Test
    void rejectsALineWithMissingColumns() {
        assertThatThrownBy(() -> FeatureRun.parse("java08\tonly two")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sameFeatureOnTwoJdksGivesTwoRowsInVersionOrder() {
        List<FeatureRow> rows = FeatureRow.group(List.of(
                FeatureRun.parse(UNPINNED_25), FeatureRun.parse(PINNED_21),
                FeatureRun.parse(RECORDS_21), FeatureRun.parse(LAMBDA_8)));

        // Module 8 before 21; inside java21 the Java 21 feature before the Java 24 one; JDK 21 before 25.
        assertThat(rows).extracting(row -> row.first().feature() + "@" + row.first().runtimeFeature())
                .containsExactly("Lambda <expressions>@8", "Record patterns@21",
                        "Synchronized pinning@21", "Synchronized pinning@25");
    }

    @Test
    void parameterizedRunsBecomeOneRow() {
        var first = FeatureRun.parse("java11\tJava EE removed\t11\t320\t\tPlatformTest.ee [1] a\t11.0.33\tPASSED\t");
        var second = FeatureRun.parse("java11\tJava EE removed\t11\t320\t\tPlatformTest.ee [2] b\t11.0.33\tFAILED\tfound it");

        FeatureRow row = FeatureRow.group(List.of(first, second)).getFirst();

        assertThat(row.testText()).isEqualTo("PlatformTest.ee x 2");
        assertThat(row.resultText()).isEqualTo("1 of 2 passed");
        assertThat(row.passed()).isFalse();
    }

    @Test
    void escapesHtmlInFeatureNamesAndShowsTheSummary() {
        String html = new HtmlReport().render(FeatureRow.group(List.of(
                FeatureRun.parse(LAMBDA_8), FeatureRun.parse(PINNED_21), FeatureRun.parse(UNPINNED_25))));

        assertThat(html).contains("Lambda &lt;expressions&gt;").doesNotContain("Lambda <expressions>");
        assertThat(html).contains("<b>2</b><span>features</span>").contains("<b>3 / 3</b>").contains("<b>8, 21, 25</b>");
        assertThat(html).contains("https://openjdk.org/jeps/491");
    }

    @Test
    void readsLogsOfAllModules(@TempDir Path root) throws Exception {
        Path java08 = Files.createDirectories(root.resolve("java08/target/feature-log"));
        Path java21 = Files.createDirectories(root.resolve("java21/target/feature-log"));
        Files.writeString(java08.resolve("LambdaTest-jdk8.tsv"), LAMBDA_8 + "\n");
        Files.writeString(java21.resolve("VirtualThreadTest-jdk21.tsv"), PINNED_21 + "\n\n");

        assertThat(new FeatureLogReader(root).readAll()).hasSize(2);
    }
}
