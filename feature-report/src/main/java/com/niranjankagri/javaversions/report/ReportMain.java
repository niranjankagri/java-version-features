package com.niranjankagri.javaversions.report;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Writes the report: {@code ReportMain <project root> <output dir>}. Maven runs it in the verify phase
 * of the feature-report module. Fails when no feature log was found, so an empty page never looks
 * like a result.
 */
public final class ReportMain {

    private ReportMain() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            throw new IllegalArgumentException("usage: ReportMain <project root> <output dir>");
        }
        List<FeatureRun> runs = new FeatureLogReader(Path.of(args[0])).readAll();
        if (runs.isEmpty()) {
            throw new IllegalStateException("No feature logs under " + args[0] + ": did the module tests run?");
        }
        List<FeatureRow> rows = FeatureRow.group(runs);
        Path out = Path.of(args[1]);
        Files.createDirectories(out);
        Path page = out.resolve("index.html");
        Files.writeString(page, new HtmlReport().render(rows), StandardCharsets.UTF_8);
        long failed = runs.stream().filter(run -> "FAILED".equals(run.result())).count();
        System.out.printf("Feature report: %d rows from %d test runs (%d failed) -> %s%n",
                rows.size(), runs.size(), failed, page.toAbsolutePath());
    }
}
