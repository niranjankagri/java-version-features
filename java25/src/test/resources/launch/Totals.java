import java.util.List;

/** A helper in a second source file, found by the launcher when DailyReport.java needs it. */
class Totals {

    static int sum(List<Integer> values) {
        return values.stream().mapToInt(Integer::intValue).sum();
    }
}
