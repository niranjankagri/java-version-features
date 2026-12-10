package com.niranjankagri.javaversions.java08;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Delivery dates with java.time (Java 8). The old java.util.Date/Calendar were mutable, counted
 * months from 0 and mixed up dates, times and time zones; java.time has a type for each idea.
 */
public final class DeliveryPlanner {

    private static final ZoneId WAREHOUSE_ZONE = ZoneId.of("Asia/Kolkata");

    /** The date {@code workingDays} working days (Monday to Friday) after {@code orderedOn}. */
    public LocalDate deliveryDate(LocalDate orderedOn, int workingDays) {
        LocalDate date = orderedOn;
        int left = workingDays;
        while (left > 0) {
            date = date.plusDays(1); // LocalDate is immutable: plusDays returns a new date
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY && date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                left--;
            }
        }
        return date;
    }

    /** The warehouse's dispatch time (India) as the customer's local time in {@code customerZone}. */
    public ZonedDateTime dispatchTimeFor(LocalDateTime warehouseTime, ZoneId customerZone) {
        return warehouseTime.atZone(WAREHOUSE_ZONE).withZoneSameInstant(customerZone);
    }

    /** How long until the cut-off for same-day dispatch; zero once it has passed. */
    public Duration untilCutOff(LocalDateTime now, LocalDateTime cutOff) {
        Duration left = Duration.between(now, cutOff);
        return left.isNegative() ? Duration.ZERO : left;
    }
}
