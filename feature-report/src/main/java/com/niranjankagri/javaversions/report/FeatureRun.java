package com.niranjankagri.javaversions.report;

/**
 * One line of a feature log: one test run of one feature on one JDK.
 *
 * @param module     the module that ran it, e.g. "java21"
 * @param feature    the test's display name, which names the feature
 * @param since      the Java release of the feature
 * @param jep        the JEP number, empty when there is none
 * @param status     "preview" or empty for a final feature
 * @param test       class and method, plus the run name of a parameterized test
 * @param runtimeJdk the full version of the JDK the test ran on
 * @param result     PASSED, FAILED or SKIPPED
 * @param detail     what the test observed, or the failure message
 */
public record FeatureRun(String module, String feature, String since, String jep, String status, String test,
                         String runtimeJdk, String result, String detail) {

    private static final int COLUMNS = 9;

    /** Parses one tab-separated line as FeatureLog writes it. */
    public static FeatureRun parse(String line) {
        String[] parts = line.split("\t", -1); // -1: keep empty trailing columns
        if (parts.length != COLUMNS) {
            throw new IllegalArgumentException("expected " + COLUMNS + " columns, got " + parts.length + ": " + line);
        }
        return new FeatureRun(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7], parts[8]);
    }

    /** True when the test passed. */
    public boolean passed() {
        return "PASSED".equals(result);
    }

    /** The feature release of the runtime JDK: "21.0.13" gives 21, "1.8.0_514" gives 8. */
    public int runtimeFeature() {
        String[] parts = runtimeJdk.split("[._+-]");
        return "1".equals(parts[0]) ? Integer.parseInt(parts[1]) : Integer.parseInt(parts[0]);
    }

    /** The module's Java version: "java08" gives 8. */
    public int moduleVersion() {
        return Integer.parseInt(module.replace("java", ""));
    }
}
