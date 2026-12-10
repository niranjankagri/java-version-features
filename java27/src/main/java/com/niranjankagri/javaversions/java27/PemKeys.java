package com.niranjankagri.javaversions.java27;

import java.security.PEMDecoder;
import java.security.PEMEncoder;
import java.security.PublicKey;

/**
 * Writes and reads keys in PEM, the "-----BEGIN PUBLIC KEY-----" text format that servers, OpenSSL
 * and cloud consoles use (preview in Java 27, third round). Before, Java code stripped the header
 * lines and Base64-decoded the rest by hand, then picked the right KeyFactory itself.
 */
public final class PemKeys {

    private PemKeys() {
    }

    /** The key as PEM text. */
    public static String toPem(PublicKey key) {
        return PEMEncoder.of().encodeToString(key);
    }

    /** The key from PEM text; the decoder finds the algorithm (RSA, EC, ...) on its own. */
    public static PublicKey fromPem(String pem) {
        return PEMDecoder.of().decode(pem, PublicKey.class);
    }
}
