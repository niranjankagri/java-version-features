package com.niranjankagri.javaversions.report;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Builds the report page: a summary, then one table per module with a row per feature and JDK.
 * Plain HTML with inline CSS, no script, so it opens straight from the CI artifact.
 */
public final class HtmlReport {

    private static final String CSS = """
            body { font-family: "Segoe UI", system-ui, sans-serif; margin: 0; background: #f6f7f9; color: #1d2430; }
            header { background: #1d2430; color: #fff; padding: 28px 40px; }
            header h1 { margin: 0 0 6px; font-size: 26px; }
            header p { margin: 0; color: #c7cedb; }
            main { padding: 24px 40px 40px; max-width: 1280px; }
            .tiles { display: flex; gap: 16px; margin-bottom: 28px; flex-wrap: wrap; }
            .tile { background: #fff; border-radius: 8px; padding: 14px 20px; min-width: 150px; box-shadow: 0 1px 2px #0002; }
            .tile b { display: block; font-size: 26px; }
            .tile span { color: #5b6577; font-size: 13px; }
            h2 { font-size: 19px; margin: 30px 0 4px; }
            h2 small { font-weight: normal; color: #5b6577; font-size: 14px; }
            table { width: 100%; border-collapse: collapse; background: #fff; border-radius: 8px; overflow: hidden;
                    box-shadow: 0 1px 2px #0002; font-size: 14px; }
            th { text-align: left; background: #e9edf3; padding: 8px 10px; font-weight: 600; }
            td { padding: 7px 10px; border-top: 1px solid #edf0f4; vertical-align: top; }
            td.test { font-family: Consolas, monospace; font-size: 12px; color: #3c4658; }
            .since { display: inline-block; min-width: 26px; text-align: center; border-radius: 10px; padding: 1px 8px;
                     background: #e3ecfb; color: #1d4ea8; font-weight: 600; }
            .preview { background: #fff1d6; color: #8a5300; border-radius: 10px; padding: 1px 7px; font-size: 12px; margin-left: 6px; }
            .ok { color: #11733b; font-weight: 600; }
            .bad { color: #b3261e; font-weight: 600; }
            .skip { color: #6b7280; }
            a { color: #1d4ea8; }
            """;

    private static final Map<String, String> MODULE_TITLES = new LinkedHashMap<>();

    static {
        MODULE_TITLES.put("java08", "Java 8|the starting point");
        MODULE_TITLES.put("java11", "Java 11|added in Java 9, 10 and 11");
        MODULE_TITLES.put("java17", "Java 17|added in Java 12 to 17");
        MODULE_TITLES.put("java21", "Java 21|added in Java 18 to 21, and the Java 24 change to virtual threads");
        MODULE_TITLES.put("java25", "Java 25|added in Java 22 to 25");
        MODULE_TITLES.put("java27", "Java 27|added in Java 26 and 27");
    }

    /** The whole page for these rows. */
    public String render(List<FeatureRow> rows) {
        var html = new StringBuilder();
        html.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"utf-8\">\n")
                .append("<title>Java version features: test report</title>\n<style>\n").append(CSS).append("</style>\n</head>\n<body>\n")
                .append("<header><h1>Java version features, 8 to 27</h1>")
                .append("<p>Each row is a feature proven by a test. In CI every module is compiled and tested on the JDK of its own version.</p></header>\n")
                .append("<main>\n");
        appendSummary(html, rows);
        Map<String, List<FeatureRow>> byModule = rows.stream()
                .collect(Collectors.groupingBy(row -> row.first().module(), LinkedHashMap::new, Collectors.toList()));
        byModule.forEach((module, moduleRows) -> appendModule(html, module, moduleRows));
        html.append("</main>\n</body>\n</html>\n");
        return html.toString();
    }

    private static void appendSummary(StringBuilder html, List<FeatureRow> rows) {
        long features = rows.stream().map(row -> row.first().module() + "|" + row.first().feature()).distinct().count();
        long runs = rows.stream().mapToLong(row -> row.runs().size()).sum();
        long passed = rows.stream().flatMap(row -> row.runs().stream()).filter(FeatureRun::passed).count();
        String jdks = rows.stream().map(row -> row.first().runtimeFeature()).distinct().sorted()
                .map(String::valueOf).collect(Collectors.joining(", "));
        long jeps = rows.stream().map(row -> row.first().jep()).filter(jep -> !jep.isEmpty()).distinct().count();
        html.append("<div class=\"tiles\">")
                .append(tile(String.valueOf(features), "features"))
                .append(tile(String.valueOf(jeps), "JEPs"))
                .append(tile(passed + " / " + runs, "test runs passed"))
                .append(tile(jdks, "JDKs the tests ran on"))
                .append("</div>\n");
    }

    private static String tile(String value, String label) {
        return "<div class=\"tile\"><b>" + escape(value) + "</b><span>" + escape(label) + "</span></div>";
    }

    private static void appendModule(StringBuilder html, String module, List<FeatureRow> rows) {
        String[] title = MODULE_TITLES.getOrDefault(module, module + "|").split("\\|", 2);
        // The id makes each module linkable: index.html#java21
        html.append("<h2 id=\"").append(escape(module)).append("\">").append(escape(title[0])).append(" <small>").append(escape(title[1]))
                .append(" &middot; module <code>").append(escape(module)).append("</code></small></h2>\n")
                .append("<table>\n<tr><th>Feature</th><th>Since</th><th>JEP</th><th>Proven by</th>")
                .append("<th>Ran on JDK</th><th>Result</th><th>What the test saw</th></tr>\n");
        for (FeatureRow row : rows) {
            FeatureRun run = row.first();
            html.append("<tr><td>").append(escape(run.feature()))
                    .append(run.status().isEmpty() ? "" : "<span class=\"preview\">" + escape(run.status()) + "</span>")
                    .append("</td><td><span class=\"since\">").append(escape(run.since())).append("</span></td><td>")
                    .append(run.jep().isEmpty() ? "&ndash;"
                            : "<a href=\"https://openjdk.org/jeps/" + escape(run.jep()) + "\">" + escape(run.jep()) + "</a>")
                    .append("</td><td class=\"test\">").append(escape(row.testText()))
                    .append("</td><td>").append(escape(run.runtimeJdk()))
                    .append("</td><td class=\"").append(resultClass(row)).append("\">").append(escape(row.resultText()))
                    .append("</td><td>").append(escape(row.detailText())).append("</td></tr>\n");
        }
        html.append("</table>\n");
    }

    private static String resultClass(FeatureRow row) {
        if (row.passed()) {
            return "ok";
        }
        return row.runs().stream().anyMatch(run -> "FAILED".equals(run.result())) ? "bad" : "skip";
    }

    /** Escapes the five characters that matter in HTML text and attributes. */
    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
