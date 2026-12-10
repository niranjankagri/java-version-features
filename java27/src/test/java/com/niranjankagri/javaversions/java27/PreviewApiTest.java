package com.niranjankagri.javaversions.java27;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.KeyPairGenerator;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

/** Preview APIs: compiled and run with --enable-preview (see this module's pom.xml). */
class PreviewApiTest extends FeatureTest {

    @Test
    @Since(value = "27", jep = 531, status = "preview")
    @DisplayName("Lazy constants: computed once on first use, even with 100 threads asking at once")
    void lazyConstants() {
        var shop = new ShopSettings();
        assertThat(shop.loads()).as("nothing loaded before first use").isZero();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 100).forEach(i -> executor.submit(shop::settings));
        }

        assertThat(shop.settings()).containsEntry("currency", "INR");
        assertThat(shop.loads()).isEqualTo(1);
    }

    @Test
    @Since(value = "27", jep = 538, status = "preview")
    @DisplayName("PEM encodings: write a public key as PEM text and read it back")
    void pemRoundTrip() throws Exception {
        var generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(256);
        var key = generator.generateKeyPair().getPublic();

        String pem = PemKeys.toPem(key);

        assertThat(pem).startsWith("-----BEGIN PUBLIC KEY-----").contains("-----END PUBLIC KEY-----");
        assertThat(PemKeys.fromPem(pem)).isEqualTo(key);
    }
}
