package com.niranjankagri.javaversions.java25;

import java.util.List;

/// A receipt line for each item, in the shop's **fixed format**.
///
/// This comment is written in Markdown (Java 23): `///` lines instead of `/** */`, and
/// Markdown instead of HTML tags. The javadoc tool turns it into the same HTML as before:
///
/// - `**bold**` becomes `<strong>`
/// - backticks become `<code>`
///
/// Unused values are named `_` (Java 22): the reader sees at once that they are not needed.
public final class Receipt {

    /// Lines such as `1. Mouse`, numbered from 1.
    ///
    /// @param items the item names, in order
    /// @return one line per item
    public List<String> lines(List<String> items) {
        var lines = new java.util.ArrayList<String>();
        for (int i = 0; i < items.size(); i++) {
            lines.add((i + 1) + ". " + items.get(i));
        }
        return lines;
    }

    /// The quantity in a pasted text such as `"3"`, or 1 when it is not a number.
    ///
    /// @param text the pasted text
    /// @return the quantity
    public int quantityOrOne(String text) {
        try {
            return Integer.parseInt(text.strip());
        } catch (NumberFormatException _) { // the exception itself is not needed
            return 1;
        }
    }

    /// How many items there are, counting with a loop variable that is never read.
    ///
    /// @param items the items
    /// @return the count
    public int count(Iterable<String> items) {
        int count = 0;
        for (var _ : items) {
            count++;
        }
        return count;
    }
}
