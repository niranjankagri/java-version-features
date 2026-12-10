import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Run directly from source (Java 11): java PriceCheck.java 799.00 10
 * The launcher compiles this file in memory and runs main; no javac step, no .class file on disk.
 */
public class PriceCheck {

    public static void main(String[] args) {
        var price = new BigDecimal(args[0]);
        var percent = Integer.parseInt(args[1]);
        var discounted = price.multiply(BigDecimal.valueOf(100 - percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        System.out.println(price + " with " + percent + "% off: " + discounted);
    }
}
