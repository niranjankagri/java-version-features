package com.niranjankagri.javaversions.java08;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;

class DateTimeApiTest extends FeatureTest {

    private final DeliveryPlanner planner = new DeliveryPlanner();

    @Test
    @Since(value = "8", jep = 150)
    @DisplayName("java.time: immutable dates, working days skip the weekend")
    void workingDays() {
        LocalDate friday = LocalDate.of(2026, 12, 4);

        assertThat(planner.deliveryDate(friday, 3)).isEqualTo(LocalDate.of(2026, 12, 9)); // Mon, Tue, Wed
        assertThat(friday).isEqualTo(LocalDate.of(2026, 12, 4)); // unchanged: no setter can change it
    }

    @Test
    @Since(value = "8", jep = 150)
    @DisplayName("java.time: time zones converted correctly (India to Berlin)")
    void timeZones() {
        ZonedDateTime berlin = planner.dispatchTimeFor(LocalDateTime.of(2026, 12, 10, 18, 0), ZoneId.of("Europe/Berlin"));

        // India is UTC+5:30, Berlin in winter UTC+1: 4 hours 30 minutes earlier.
        assertThat(berlin.toLocalDateTime()).isEqualTo(LocalDateTime.of(2026, 12, 10, 13, 30));
    }

    @Test
    @Since(value = "8", jep = 150)
    @DisplayName("java.time: Duration between two times")
    void durations() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 10, 15, 20);

        assertThat(planner.untilCutOff(now, now.withHour(17).withMinute(0))).isEqualTo(Duration.ofMinutes(100));
        assertThat(planner.untilCutOff(now, now.withHour(9))).isEqualTo(Duration.ZERO);
    }
}
