package com.niranjankagri.javaversions.java25;

import java.math.BigDecimal;

/**
 * A gift card is a product with a fixed value. Its constructor checks the value BEFORE calling
 * super(...): flexible constructor bodies (Java 25). Before, super(...) had to be the first statement,
 * so the check could only run after the parent was built, or had to hide in a static helper.
 */
public final class GiftCard extends CatalogItem {

    private static final BigDecimal MAX_VALUE = new BigDecimal("10000");

    public GiftCard(BigDecimal value) {
        if (value.signum() <= 0 || value.compareTo(MAX_VALUE) > 0) {
            throw new IllegalArgumentException("a gift card is worth 1 to 10000, not " + value);
        }
        String name = "Gift card " + value.stripTrailingZeros().toPlainString(); // prepare the arguments
        super(name, value);
    }
}
