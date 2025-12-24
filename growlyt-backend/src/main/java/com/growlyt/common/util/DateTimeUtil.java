package com.growlyt.common.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for date and time operations.
 */
public final class DateTimeUtil {

    private DateTimeUtil() {
        // Utility class
    }

    public static final ZoneId UTC = ZoneId.of("UTC");
    public static final DateTimeFormatter ISO_DATE_TIME = DateTimeFormatter.ISO_INSTANT;
    public static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    /**
     * Get current UTC instant.
     */
    public static Instant now() {
        return Instant.now();
    }

    /**
     * Get current UTC date.
     */
    public static LocalDate today() {
        return LocalDate.now(UTC);
    }

    /**
     * Convert LocalDateTime to Instant (assuming UTC).
     */
    public static Instant toInstant(LocalDateTime localDateTime) {
        return localDateTime.toInstant(ZoneOffset.UTC);
    }

    /**
     * Convert Instant to LocalDateTime (UTC).
     */
    public static LocalDateTime toLocalDateTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, UTC);
    }

    /**
     * Convert Instant to LocalDateTime in a specific timezone.
     */
    public static LocalDateTime toLocalDateTime(Instant instant, ZoneId zoneId) {
        return LocalDateTime.ofInstant(instant, zoneId);
    }

    /**
     * Check if an instant has expired.
     */
    public static boolean isExpired(Instant instant) {
        return instant != null && instant.isBefore(Instant.now());
    }

    /**
     * Check if an instant is in the future.
     */
    public static boolean isFuture(Instant instant) {
        return instant != null && instant.isAfter(Instant.now());
    }

    /**
     * Get instant at start of today (UTC).
     */
    public static Instant startOfToday() {
        return today().atStartOfDay(UTC).toInstant();
    }

    /**
     * Get instant at end of today (UTC).
     */
    public static Instant endOfToday() {
        return today().plusDays(1).atStartOfDay(UTC).toInstant().minusNanos(1);
    }

    /**
     * Add duration to current time.
     */
    public static Instant plusMinutes(int minutes) {
        return Instant.now().plus(minutes, ChronoUnit.MINUTES);
    }

    /**
     * Add hours to current time.
     */
    public static Instant plusHours(int hours) {
        return Instant.now().plus(hours, ChronoUnit.HOURS);
    }

    /**
     * Add days to current time.
     */
    public static Instant plusDays(int days) {
        return Instant.now().plus(days, ChronoUnit.DAYS);
    }

    /**
     * Format instant to ISO string.
     */
    public static String format(Instant instant) {
        return ISO_DATE_TIME.format(instant);
    }

    /**
     * Parse ISO string to instant.
     */
    public static Instant parse(String isoString) {
        return Instant.parse(isoString);
    }

    /**
     * Calculate duration between two instants in seconds.
     */
    public static long secondsBetween(Instant start, Instant end) {
        return ChronoUnit.SECONDS.between(start, end);
    }
}
