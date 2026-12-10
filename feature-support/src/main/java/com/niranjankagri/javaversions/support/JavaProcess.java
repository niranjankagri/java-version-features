package com.niranjankagri.javaversions.support;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Starts the {@code java} launcher of the JVM the tests run on, for features that only show from
 * outside: running a source file directly, GC choice, scheduler settings. Using the same JDK matters:
 * in CI the java11 tests must start JDK 11's launcher, not whatever is on the PATH.
 */
public final class JavaProcess {

    /** Exit code and everything the process printed (stdout and stderr together). */
    public static final class Result {
        private final int exitCode;
        private final String output;

        Result(int exitCode, String output) {
            this.exitCode = exitCode;
            this.output = output;
        }

        public int exitCode() {
            return exitCode;
        }

        public String output() {
            return output;
        }
    }

    private JavaProcess() {
    }

    /** Runs {@code java <arguments>} in {@code workDir} and waits up to 60 seconds. */
    public static Result run(File workDir, String... arguments) {
        String launcher = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
        List<String> command = new ArrayList<String>();
        command.add(launcher);
        command.addAll(Arrays.asList(arguments));
        try {
            final Process process = new ProcessBuilder(command).directory(workDir).redirectErrorStream(true).start();
            // Read on another thread: reading here would block until the process ends, so a hung
            // process would never reach the timeout below.
            final ByteArrayOutputStream output = new ByteArrayOutputStream();
            Thread reader = new Thread(new Runnable() {
                @Override
                public void run() {
                    copy(process.getInputStream(), output);
                }
            });
            reader.start();
            if (!process.waitFor(60, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new IllegalStateException("Timed out: " + command);
            }
            reader.join(5000);
            return new Result(process.exitValue(), new String(output.toByteArray(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Could not start " + command, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted: " + command, e);
        }
    }

    // InputStream.transferTo is Java 9; this module stays on Java 8.
    private static void copy(InputStream in, ByteArrayOutputStream out) {
        byte[] buffer = new byte[8192];
        try {
            for (int n = in.read(buffer); n != -1; n = in.read(buffer)) {
                synchronized (out) {
                    out.write(buffer, 0, n);
                }
            }
        } catch (IOException e) {
            // the process was killed; keep what was read so far
        }
    }
}
