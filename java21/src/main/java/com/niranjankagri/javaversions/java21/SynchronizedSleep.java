package com.niranjankagri.javaversions.java21;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Measures whether a virtual thread that blocks inside {@code synchronized} holds on to its carrier
 * thread ("pinning"). Started in its own JVM with one carrier thread:
 * <pre>java -Djdk.virtualThreadScheduler.parallelism=1 -Djdk.virtualThreadScheduler.maxPoolSize=1 ...</pre>
 * Five virtual threads each sleep 200 ms inside a synchronized block (each on its own lock, so they
 * do not wait for each other).
 * <ul>
 *   <li>Java 21 to 23: a virtual thread cannot unmount inside synchronized, so it pins the only carrier
 *       and the sleeps run one after another: about 1000 ms.</li>
 *   <li>Java 24 and later (JEP 491): it unmounts and the sleeps overlap: about 200 ms.</li>
 * </ul>
 * Prints one line: {@code elapsedMillis=<n>}.
 */
public final class SynchronizedSleep {

    static final int THREADS = 5;
    static final Duration SLEEP = Duration.ofMillis(200);

    private SynchronizedSleep() {
    }

    public static void main(String[] args) throws InterruptedException {
        long start = System.nanoTime();
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            Object lock = new Object();
            threads.add(Thread.ofVirtual().start(() -> {
                synchronized (lock) {
                    sleep();
                }
            }));
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.println("elapsedMillis=" + Duration.ofNanos(System.nanoTime() - start).toMillis());
    }

    private static void sleep() {
        try {
            Thread.sleep(SLEEP);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
