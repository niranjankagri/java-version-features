package com.niranjankagri.javaversions.java11;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.JavaProcess;
import com.niranjankagri.javaversions.support.Since;

/** Changes to the platform itself: the launcher, removed modules, file helpers, process info. */
class PlatformChangesTest extends FeatureTest {

    @Test
    @Since(value = "11", jep = 330)
    @DisplayName("Source-file launch: java PriceCheck.java runs a source file without javac")
    void runSourceFileDirectly() throws URISyntaxException {
        File launchDir = new File(getClass().getResource("/launch/PriceCheck.java").toURI()).getParentFile();

        JavaProcess.Result result = JavaProcess.run(launchDir, "PriceCheck.java", "799.00", "10");

        assertThat(result.exitCode()).isZero();
        assertThat(result.output().strip()).isEqualTo("799.00 with 10% off: 719.10");
    }

    @ParameterizedTest
    @ValueSource(strings = {"javax.xml.bind.JAXBContext", "javax.xml.ws.Service", "javax.activation.DataHandler"})
    @Since(value = "11", jep = 320)
    @DisplayName("Java EE and CORBA modules removed: their classes are no longer in the JDK")
    void javaEeModulesRemoved(String className) {
        // On Java 8 these classes are there; a Java 11+ application needs them as Maven dependencies.
        assertThatThrownBy(() -> Class.forName(className)).isInstanceOf(ClassNotFoundException.class);
    }

    @Test
    @Since("11")
    @DisplayName("Files.writeString and readString: a text file in one call each")
    void filesReadAndWriteString(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("prices.txt");

        Files.writeString(file, "Pen;30.00\n");

        assertThat(Files.readString(file)).isEqualTo("Pen;30.00\n");
    }

    @Test
    @Since(value = "9", jep = 102)
    @DisplayName("Process API: the JVM's own process id and command, without native code")
    void processHandle() {
        ProcessHandle self = ProcessHandle.current();

        assertThat(self.pid()).isPositive();
        assertThat(self.info().command()).hasValueSatisfying(command -> assertThat(command).contains("java"));
    }

    @Test
    @Since(value = "9", jep = 213)
    @DisplayName("Private interface methods: two default methods share one helper")
    void privateInterfaceMethods() {
        ShippingFee standard = new ShippingFee() {
            @Override
            public BigDecimal freeFrom() {
                return new BigDecimal("999");
            }

            @Override
            public BigDecimal flatFee() {
                return new BigDecimal("49.50");
            }
        };

        assertThat(standard.feeFor(new BigDecimal("500"))).isEqualByComparingTo("50"); // 49.50 rounded
        assertThat(standard.feeFor(new BigDecimal("1200"))).isEqualByComparingTo("0");
        assertThat(standard.expressFeeFor(new BigDecimal("500"))).isEqualByComparingTo("100");
    }
}
