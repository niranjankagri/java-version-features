package com.niranjankagri.javaversions.support;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a test as the proof of one Java feature: the release that made it final (or, for previews,
 * the release being shown) and its JDK Enhancement Proposal. {@link FeatureLog} reads it and writes
 * it into the feature log, so the report can say "since Java 16, JEP 395, proven by this test".
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Since {

    /** The Java release, e.g. {@code "16"}. */
    String value();

    /** The JEP number; 0 when the change had no JEP of its own (small API additions). */
    int jep() default 0;

    /** Status if the feature is not final in that release, e.g. {@code "preview"}. Empty when final. */
    String status() default "";
}
