package com.globalticketing.common.validation;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public final class ValidationUtils {

    private static final Pattern SEAT_ID_PATTERN = Pattern.compile("^[A-Za-z0-9._-]{1,64}$");

    private ValidationUtils() {
    }

    public static <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null");
        }
        return value;
    }

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }

    public static long requireNonNegative(long value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
        return value;
    }

    public static BigDecimal requireNonNegative(BigDecimal value, String fieldName) {
        requireNonNull(value, fieldName);
        if (value.signum() < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
        return value;
    }

    public static String requireSeatId(String seatId) {
        String normalized = requireNonBlank(seatId, "seatId");
        if (!SEAT_ID_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("seatId must contain 1 to 64 letters, numbers, dots, underscores, or dashes");
        }
        return normalized;
    }
}
