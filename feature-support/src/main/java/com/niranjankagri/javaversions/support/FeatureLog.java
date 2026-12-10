package com.niranjankagri.javaversions.support;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Optional;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

/**
 * JUnit extension that writes one tab-separated line per {@link Since} test after it ran:
 * <pre>module  feature  since  jep  status  test  runtime-jdk  result  detail</pre>
 * One file per test class and runtime JDK ({@code <Class>-jdk<N>.tsv} in {@code feature.log.dir}),
 * because the same test class can run on two JDKs in one build (the pinning test does).
 * The feature-report module reads these files.
 */
public class FeatureLog implements TestWatcher {

    // Set by the running test, read when it finishes. JUnit calls the watcher on the test's thread.
    private static final ThreadLocal<String> OBSERVED = new ThreadLocal<String>();

    /**
     * Lets a test record what it saw, e.g. "pinned: 5 sleeps took 1003 ms", for the detail column of
     * a passed test. Useful when the same test passes on two JDKs for different reasons.
     */
    public static void observed(String text) {
        OBSERVED.set(text);
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        write(context, "PASSED", takeObserved());
    }

    private static String takeObserved() {
        String text = OBSERVED.get();
        OBSERVED.remove();
        return text == null ? "" : text;
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        takeObserved(); // a failure message says more than what the test saw before failing
        write(context, "FAILED", String.valueOf(cause.getMessage()));
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        takeObserved();
        write(context, "SKIPPED", String.valueOf(cause.getMessage()));
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        write(context, "SKIPPED", reason.orElse(""));
    }

    private void write(ExtensionContext context, String result, String detail) {
        Since since = context.getRequiredTestMethod().getAnnotation(Since.class);
        String dir = System.getProperty("feature.log.dir");
        if (since == null || dir == null) {
            return; // not a feature test, or run from an IDE without the Maven properties
        }
        Class<?> testClass = context.getRequiredTestClass();
        String feature = context.getDisplayName();
        String test = testClass.getSimpleName() + "." + context.getRequiredTestMethod().getName();
        // One run of a parameterized test: its own name is "[1] value"; the feature is the method's name.
        ExtensionContext parent = context.getParent().orElse(null);
        if (parent != null && parent.getTestMethod().isPresent()) {
            test = test + " " + feature;
            feature = parent.getDisplayName();
        }
        String line = String.join("\t",
                clean(System.getProperty("feature.module", "?")),
                clean(feature),
                clean(since.value()),
                since.jep() == 0 ? "" : String.valueOf(since.jep()),
                clean(since.status()),
                clean(test),
                clean(RuntimeJdk.version()),
                result,
                clean(detail)) + "\n";
        Path file = Paths.get(dir, testClass.getSimpleName() + "-jdk" + RuntimeJdk.feature() + ".tsv");
        append(file, line);
    }

    // Tests of one class may run in parallel in the future; keep the lines whole.
    private static synchronized void append(Path file, String line) {
        try {
            Files.createDirectories(file.getParent());
            try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                out.write(line);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not write the feature log " + file, e);
        }
    }

    /** Tabs and line breaks would break the line format; a long failure message is cut. */
    private static String clean(String text) {
        String flat = text.replace('\t', ' ').replace('\r', ' ').replace('\n', ' ').trim();
        return flat.length() > 300 ? flat.substring(0, 300) + "..." : flat;
    }
}
