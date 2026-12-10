package com.niranjankagri.javaversions.java11;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Reads a price list pasted from a spreadsheet: one "name;price" per line, with blank lines, comments
 * ("#") and stray spaces (including Unicode spaces). Uses the String methods of Java 11:
 * lines(), strip(), isBlank() and repeat().
 */
public final class PriceListParser {

    /** Product name to price, names in alphabetical order. */
    public Map<String, BigDecimal> parse(String text) {
        return text.lines()                                   // splits on \n, \r\n and \r alike
                .map(String::strip)                           // trim() only removes chars <= ' '; strip() knows Unicode spaces
                .filter(line -> !line.isBlank() && !line.startsWith("#"))
                .map(line -> line.split(";"))
                .collect(Collectors.toMap(
                        parts -> parts[0].strip(),
                        parts -> new BigDecimal(parts[1].strip()),
                        (first, second) -> second,             // a name listed twice: the later price wins
                        TreeMap::new));
    }

    /** A plain-text table of the prices, with a ruler line made by repeat(). */
    public String format(Map<String, BigDecimal> prices) {
        var out = new StringBuilder();
        out.append("Product      Price\n").append("-".repeat(18)).append('\n');
        prices.forEach((name, price) -> out.append(name).append(" ".repeat(Math.max(1, 13 - name.length())))
                .append(price).append('\n'));
        return out.toString();
    }
}
