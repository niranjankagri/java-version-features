package com.niranjankagri.javaversions.java21;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureLog;
import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.JavaProcess;
import com.niranjankagri.javaversions.support.RuntimeJdk;
import com.niranjankagri.javaversions.support.Since;

class VirtualThreadTest extends FeatureTest {

    @Test
    @Since(value = "21", jep = 444)
    @DisplayName("Virtual threads: 10,000 blocking lookups at once finish in about the time of one")
    void tenThousandBlockingTasks() throws Exception {
        var products = IntStream.range(0, 10_000).mapToObj(i -> "product-" + i).toList();
        var lookup = new StockLookup(Duration.ofMillis(200));

        long start = System.nanoTime();
        long inStock = lookup.countInStock(products);
        long millis = Duration.ofNanos(System.nanoTime() - start).toMillis();

        // "product-" has 8 characters: even length for 2-digit (90) and 4-digit (9,000) numbers
        assertThat(inStock).isEqualTo(9_090);
        // 10,000 platform threads of 200 ms each on a small pool would take minutes; here a few seconds at most.
        assertThat(millis).isLessThan(10_000);
        FeatureLog.observed("10,000 tasks of 200 ms took " + millis + " ms");
    }

    @Test
    @Since(value = "21", jep = 444)
    @DisplayName("Virtual threads: created with Thread.ofVirtual, run on a carrier from a small pool")
    void virtualThreadBasics() throws InterruptedException {
        var seen = new boolean[1];
        Thread thread = Thread.ofVirtual().name("stock-check").start(() -> seen[0] = Thread.currentThread().isVirtual());
        thread.join();

        assertThat(thread.isVirtual()).isTrue();
        assertThat(seen[0]).isTrue();
        assertThat(Thread.currentThread().isVirtual()).isFalse(); // the JUnit thread is a platform thread
    }

    /**
     * The same check on two JDKs (CI runs this class on JDK 21 and again on JDK 25): before Java 24 a
     * virtual thread blocking inside synchronized pins its carrier; from Java 24 on it does not.
     */
    @Test
    @Since(value = "24", jep = 491)
    @DisplayName("Virtual threads in synchronized code: no pinning from Java 24 (same test run on JDK 21 and 25)")
    void synchronizedNoLongerPins() throws URISyntaxException {
        File classes = new File(SynchronizedSleep.class.getProtectionDomain().getCodeSource().getLocation().toURI());

        JavaProcess.Result result = JavaProcess.run(classes,
                "-Djdk.virtualThreadScheduler.parallelism=1", "-Djdk.virtualThreadScheduler.maxPoolSize=1",
                "-cp", classes.getPath(), SynchronizedSleep.class.getName());

        assertThat(result.exitCode()).as(result.output()).isZero();
        long millis = Long.parseLong(result.output().strip().replace("elapsedMillis=", ""));
        long oneSleep = SynchronizedSleep.SLEEP.toMillis();
        long allInARow = oneSleep * SynchronizedSleep.THREADS;
        if (RuntimeJdk.feature() >= 24) {
            assertThat(millis).as("sleeps should overlap").isLessThan(allInARow / 2);
            FeatureLog.observed("JDK " + RuntimeJdk.feature() + ": not pinned, 5 sleeps of 200 ms took " + millis + " ms");
        } else {
            assertThat(millis).as("sleeps should run one after another").isGreaterThanOrEqualTo(allInARow - oneSleep / 2);
            FeatureLog.observed("JDK " + RuntimeJdk.feature() + ": pinned, 5 sleeps of 200 ms took " + millis + " ms");
        }
    }
}
