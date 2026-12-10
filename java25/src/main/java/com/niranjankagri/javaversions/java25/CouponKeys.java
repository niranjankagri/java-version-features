package com.niranjankagri.javaversions.java25;

// One line instead of a list of imports (Java 25): every public type of the packages java.base
// exports. Here that covers java.util.HexFormat, java.nio.charset.StandardCharsets,
// java.security.GeneralSecurityException, javax.crypto.KDF and javax.crypto.spec.HKDFParameterSpec.
import module java.base;

/**
 * Derives a per-campaign signing key for coupon codes from one master secret, with the Key Derivation
 * Function API (Java 25) and HKDF. Before Java 25 there was no KDF API in the JDK: HKDF had to be
 * written by hand on top of Mac or taken from a library.
 */
public final class CouponKeys {

    private final byte[] masterSecret;
    private final byte[] salt;

    public CouponKeys(byte[] masterSecret, byte[] salt) {
        this.masterSecret = masterSecret.clone();
        this.salt = salt.clone();
    }

    /** A 32-byte key for one campaign, as hex. The same campaign always gets the same key. */
    public String keyFor(String campaign) throws GeneralSecurityException {
        // The campaign name is HKDF's "info": it keeps the campaigns' keys apart.
        return HexFormat.of().formatHex(derive(campaign.getBytes(StandardCharsets.UTF_8), 32)); // HexFormat: Java 17
    }

    /** HKDF-SHA256 extract-then-expand: {@code length} bytes for this {@code info}. */
    public byte[] derive(byte[] info, int length) throws GeneralSecurityException {
        KDF hkdf = KDF.getInstance("HKDF-SHA256");
        var spec = HKDFParameterSpec.ofExtract()
                .addIKM(masterSecret)
                .addSalt(salt)
                .thenExpand(info, length);
        return hkdf.deriveData(spec);
    }
}
