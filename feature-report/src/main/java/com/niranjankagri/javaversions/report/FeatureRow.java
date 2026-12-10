package com.niranjankagri.javaversions.report;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * One row of the report: one feature on one JDK. A parameterized test gives several runs of the same
 * feature; they become one row ("3 of 3 passed").
 *
 * @param first the first run (module, feature, release, JEP, status and JDK are the same in every run)
 * @param runs  all runs of the feature on this JDK
 */
public record FeatureRow(FeatureRun first, List<FeatureRun> runs) {

    /** Rows sorted by module version, then the feature's release, then the JDK, then the name. */
    static final Comparator<FeatureRow> ORDER = Comparator
            .comparingInt((FeatureRow row) -> row.first().moduleVersion())
            .thenComparingInt(row -> Integer.parseInt(row.first().since()))
            .thenComparing(row -> row.first().feature())
            .thenComparingInt(row -> row.first().runtimeFeature());

    /** Groups runs into rows: same module, feature and runtime JDK form one row. */
    public static List<FeatureRow> group(List<FeatureRun> runs) {
        Map<String, List<FeatureRun>> byKey = runs.stream().collect(Collectors.groupingBy(
                run -> run.module() + "|" + run.feature() + "|" + run.runtimeJdk(),
                LinkedHashMap::new, Collectors.toList()));
        return byKey.values().stream()
                .map(group -> new FeatureRow(group.getFirst(), List.copyOf(group)))
                .sorted(ORDER)
                .toList();
    }

    /** True when every run passed. */
    public boolean passed() {
        return runs.stream().allMatch(FeatureRun::passed);
    }

    /** "PASSED", or "2 of 3 passed" when a parameterized run failed, "FAILED" for a single run. */
    public String resultText() {
        long passed = runs.stream().filter(FeatureRun::passed).count();
        if (runs.size() == 1) {
            return first.result();
        }
        return passed == runs.size() ? "PASSED (" + passed + " runs)" : passed + " of " + runs.size() + " passed";
    }

    /** The test names; for a parameterized test the method once, with the number of runs. */
    public String testText() {
        if (runs.size() == 1) {
            return first.test();
        }
        String method = first.test().split(" ")[0];
        return method + " x " + runs.size();
    }

    /** What the runs observed, without repeats. */
    public String detailText() {
        return runs.stream().map(FeatureRun::detail).filter(text -> !text.isEmpty()).distinct()
                .collect(Collectors.joining("; "));
    }
}
