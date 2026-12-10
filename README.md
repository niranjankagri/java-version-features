# Java version features, 8 to 27

[![CI](https://github.com/niranjankagri/java-version-features/actions/workflows/ci.yml/badge.svg)](https://github.com/niranjankagri/java-version-features/actions/workflows/ci.yml)

What each Java release added, from Java 8 to Java 27, shown on one small shop domain (products, orders,
payments) and **proven by tests that run on the real JDK of each version**. The java08 module is compiled
by JDK 8's javac and tested on a JDK 8 JVM, java11 on JDK 11, and so on up to JDK 27. A feature that is
not in that version cannot compile, and a runtime change that did not happen fails its test.

Every test carries the release and JEP of the feature it proves. A JUnit extension logs each run, and the
last module turns the logs into an HTML report. Each row gives the feature, the release, the JEP link, the
test, the JDK it ran on and what the test saw.

| | |
|---|---|
| Modules | 6 feature modules (`java08`, `java11`, `java17`, `java21`, `java25`, `java27`) + `feature-support` + `feature-report` |
| Coverage | 66 features and 41 JEPs from Java 8 to 27, grouped by the long-term-support lines plus the newest release |
| Tests | 71 feature tests (74 runs in CI: the virtual-thread tests also run on JDK 25) + 6 report tests |
| JDKs in CI | Temurin 8, 11, 17, 21, 25, 27, one per module, through Maven toolchains |
| Stack | Maven 3.10 (wrapper), JUnit 5.14 (the last line that runs on Java 8), AssertJ 3.27, GitHub Actions |

![Feature report: summary and the Java 8 module](docs/images/report-overview.png)

## What each module shows

Each module holds what became available since the module before it, written in that version's style. The
same kind of code gets shorter from module to module: the hand-written `Product` class of java08 is a
one-line record in java17, and the `instanceof` chain of java17 becomes one exhaustive `switch` in java21.

| Module | Releases | Features (JEP) |
|---|---|---|
| `java08` | 8 | lambdas, method references, default and static interface methods (126), streams (107), Optional, java.time (150), CompletableFuture (155) |
| `java11` | 9-11 | HTTP client against a local service (321), `var` (286) and `var` in lambdas (323), `List/Set/Map.of` (269), `List.copyOf`, String `lines/strip/isBlank/repeat`, Optional and Stream additions, `java File.java` (330), Java EE modules removed (320), ProcessHandle (102), private interface methods (213) |
| `java17` | 12-17 | records (395), sealed interfaces (409), `instanceof` patterns (394), switch expressions (361), text blocks (378), `Stream.toList`, helpful NullPointerExceptions (358), strong encapsulation of JDK internals (403) |
| `java21` | 18-21, 24 | virtual threads (444), pattern matching for switch with guards and `case null` (441), record patterns (440), sequenced collections (431); and JEP 491 from Java 24, measured on two JDKs (below) |
| `java25` | 22-25 | stream gatherers, built-in and custom (485), scoped values (506), code before `super(...)` (513), `import module` (511), key derivation API checked against the RFC 5869 test vector (510), `void main()` source files (512), multi-file source launch (458), unnamed variables `_` (456), C `strlen` via the foreign function API (454), Markdown doc comments rendered by javadoc (467) |
| `java27` | 26-27 | G1 also on a 1-CPU machine (523), compact object headers by default (534), post-quantum hybrid key exchange first in TLS 1.3 (527), HTTP/3 (517), Applet API removed (504); preview: lazy constants (531), PEM encodings (538) |

Left out on purpose: features that were only ever previews and then withdrawn (string templates were a
preview in Java 21 and 22 and removed in 23), and incubator APIs (the Vector API).

## One test, two JDKs: synchronized and virtual threads

Until Java 23, a virtual thread that blocks inside a `synchronized` block cannot leave its carrier thread
("pinning"). JEP 491 (Java 24) removed that limit. `VirtualThreadTest.synchronizedNoLongerPins` starts a JVM
with one carrier thread and lets five virtual threads each sleep 200 ms inside `synchronized`. CI runs the
same test on JDK 21 and again on JDK 25:

| JDK | What the test saw |
|---|---|
| 21 | pinned: the sleeps ran one after another, about 1000 ms |
| 25 | not pinned: the sleeps overlapped, about 200 ms |

![Feature report: the java21 module, the pinning test on JDK 21 and JDK 25](docs/images/report-java21.png)

## How a feature is proven

1. **Compiled for its version.** The parent POM sets each module's Java version. With `-Ptoolchains` (CI)
   Maven picks that JDK for javac and for the test JVM. Without it, one JDK 27 compiles every module with
   `--release <version>`, and javac still rejects any API newer than that version.
2. **Tested.** Each feature test extends `FeatureTest` and is annotated `@Since(value = "16", jep = 395)`.
   Runtime facts (GC choice, scheduler behaviour, the source launcher) are checked in a child JVM started
   from the same JDK (`JavaProcess`), so java11's launcher test really runs JDK 11's `java`.
3. **Logged.** `FeatureLog`, a JUnit `TestWatcher`, writes one line per test: module, feature, release,
   JEP, test, the runtime JDK, result, and what the test observed.
4. **Reported.** `feature-report` reads all logs in the `verify` phase and writes
   `feature-report/target/feature-report/index.html`. CI keeps it as the `feature-report` artifact and
   puts the same table into the run summary.

## Design

| Pattern / practice | Where |
|---|---|
| Base test class | `FeatureTest` registers the logging extension once; a test cannot forget it |
| Annotation as metadata | `@Since(value, jep, status)` on every feature test feeds the report |
| Observer (JUnit extension) | `FeatureLog` watches test results without the tests knowing |
| Test data objects | `SampleOrders` (java08) builds the shop's products, customers and orders once |
| Value objects | hand-written in java08 (`Product`, `Order`), records from java17 on |
| Strategy | `PriceRule` (java08): discounts as interchangeable functions, combined with `andThen` |
| Sealed hierarchy | `Payment` (java17, java21): the compiler checks every payment type is handled |
| Facade | `JavaProcess`: one call to start the running JDK's launcher and collect its output |
| Pipeline: reader, grouping, renderer | `FeatureLogReader` -> `FeatureRow.group` -> `HtmlReport` |

## How to run

Requires a JDK 27 (Maven comes with the wrapper).

```bash
./mvnw verify                 # all modules on JDK 27 with --release per module
# report: feature-report/target/feature-report/index.html
```

With every JDK installed, the way CI builds:

```bash
./mvnw -Ptoolchains -t toolchains.xml verify
```

`toolchains.xml` lists one `<toolchain>` of type `jdk` per version (8, 11, 17, 21, 25, 27) with its
`jdkHome`; the CI workflow shows how it is generated.

One module: `./mvnw -pl feature-support,java21 verify`.

## Project structure

```
pom.xml                      parent: modules, versions, release-flag and toolchains profiles
feature-support/             Java 8: @Since, FeatureTest, FeatureLog, JavaProcess, RuntimeJdk
java08/ ... java27/          one module per release line: src/main (the shop code), src/test (feature tests)
feature-report/              Java 27: reads the feature logs, writes the HTML report
.github/workflows/ci.yml     toolchains job (6 JDKs) + one-JDK job; weekly run on Mondays
docs/images/                 report screenshots for this README
```

## License

MIT
