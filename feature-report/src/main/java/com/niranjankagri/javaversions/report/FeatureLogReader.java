package com.niranjankagri.javaversions.report;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** Finds and reads the feature logs of all modules: {@code <root>/<module>/target/feature-log/*.tsv}. */
public final class FeatureLogReader {

    private final Path projectRoot;

    public FeatureLogReader(Path projectRoot) {
        this.projectRoot = projectRoot;
    }

    /** Every run in every log, in file-name order (the rows are sorted later). */
    public List<FeatureRun> readAll() {
        try (Stream<Path> modules = Files.list(projectRoot)) {
            return modules
                    .map(module -> module.resolve("target").resolve("feature-log"))
                    .filter(Files::isDirectory)
                    .flatMap(FeatureLogReader::logFiles)
                    .sorted()
                    .flatMap(FeatureLogReader::lines)
                    .filter(line -> !line.isBlank())
                    .map(FeatureRun::parse)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not list the modules in " + projectRoot, e);
        }
    }

    private static Stream<Path> logFiles(Path dir) {
        try (Stream<Path> files = Files.list(dir)) {
            return files.filter(file -> file.toString().endsWith(".tsv")).toList().stream();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Stream<String> lines(Path file) {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8).stream();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
