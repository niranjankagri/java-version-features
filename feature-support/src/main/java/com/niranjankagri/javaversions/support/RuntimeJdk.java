package com.niranjankagri.javaversions.support;

/** Facts about the JVM the tests run on. */
public final class RuntimeJdk {

    private RuntimeJdk() {
    }

    /**
     * The feature release of the running JVM: 8 for "1.8", 21 for "21". Java 8 has no
     * {@code Runtime.version()}, so it is read from the specification version.
     */
    public static int feature() {
        String spec = System.getProperty("java.specification.version");
        return Integer.parseInt(spec.startsWith("1.") ? spec.substring(2) : spec);
    }

    /** Full version for the report, e.g. "21.0.13". */
    public static String version() {
        return System.getProperty("java.version");
    }
}
