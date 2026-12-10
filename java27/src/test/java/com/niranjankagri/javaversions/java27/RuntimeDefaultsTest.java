package com.niranjankagri.javaversions.java27;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.net.http.HttpClient;
import java.util.Arrays;

import javax.net.ssl.SSLContext;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureLog;
import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.JavaProcess;
import com.niranjankagri.javaversions.support.Since;
import com.sun.management.HotSpotDiagnosticMXBean;

/** Changes you get just by running on JDK 26 or 27, with no code change. */
class RuntimeDefaultsTest extends FeatureTest {

    @Test
    @Since(value = "27", jep = 523)
    @DisplayName("G1 is the default collector everywhere, also on a 1-CPU, small-memory machine")
    void g1EverywhereByDefault() {
        // Until JDK 26 such a "client-class" machine (1 CPU or < 1792 MB) got the Serial collector.
        JavaProcess.Result result = JavaProcess.run(new File("."),
                "-XX:ActiveProcessorCount=1", "-Xmx512m", "-XX:+PrintFlagsFinal", "-version");

        assertThat(flag(result.output(), "UseG1GC")).isEqualTo("true");
        assertThat(flag(result.output(), "UseSerialGC")).isEqualTo("false");
        FeatureLog.observed("1 CPU, 512 MB heap: UseG1GC=true, UseSerialGC=false");
    }

    @Test
    @Since(value = "27", jep = 534)
    @DisplayName("Compact object headers are on by default (8-byte instead of 12-byte headers)")
    void compactObjectHeadersByDefault() {
        var option = ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class)
                .getVMOption("UseCompactObjectHeaders");

        assertThat(option.getValue()).isEqualTo("true");
        assertThat(option.getOrigin()).as("not switched on by a flag").isEqualTo(com.sun.management.VMOption.Origin.DEFAULT);
    }

    @Test
    @Since(value = "27", jep = 527)
    @DisplayName("TLS 1.3 offers the post-quantum hybrid key exchange X25519MLKEM768 first")
    void postQuantumHybridKeyExchange() throws Exception {
        String[] groups = SSLContext.getDefault().getDefaultSSLParameters().getNamedGroups();

        assertThat(groups[0]).isEqualTo("X25519MLKEM768");
        FeatureLog.observed("default groups: " + String.join(", ", Arrays.copyOf(groups, 3)) + ", ...");
    }

    @Test
    @Since(value = "26", jep = 517)
    @DisplayName("HTTP/3 in the HTTP client: a client can ask for HTTP/3")
    void http3() {
        var client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_3).build();

        assertThat(client.version()).isEqualTo(HttpClient.Version.HTTP_3);
    }

    @Test
    @Since(value = "26", jep = 504)
    @DisplayName("Applet API removed: java.applet is gone from the JDK")
    void appletApiRemoved() {
        assertThatThrownBy(() -> Class.forName("java.applet.Applet")).isInstanceOf(ClassNotFoundException.class);
    }

    // A -XX:+PrintFlagsFinal line looks like: "     bool UseG1GC     = true     {product} {ergonomic}"
    private static String flag(String output, String name) {
        return output.lines()
                .filter(line -> line.contains(" " + name + " "))
                .map(line -> line.split("=")[1].strip().split("\\s+")[0])
                .findFirst()
                .orElseThrow(() -> new AssertionError(name + " not in the output"));
    }
}
