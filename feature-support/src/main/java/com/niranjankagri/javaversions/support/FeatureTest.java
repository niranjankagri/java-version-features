package com.niranjankagri.javaversions.support;

import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Base class of every feature test. It only registers {@link FeatureLog}, so a test class cannot
 * forget it and every {@link Since} test ends up in the report.
 */
@ExtendWith(FeatureLog.class)
public abstract class FeatureTest {
}
