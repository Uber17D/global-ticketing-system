package com.globalticketing.common.redis;

import java.util.UUID;

import com.globalticketing.common.validation.ValidationUtils;

public final class RedisKeys {

    private RedisKeys() {
    }

    public static String eventBitmap(UUID eventId) {
        ValidationUtils.requireNonNull(eventId, "eventId");
        return "event:%s:bitmap".formatted(eventId);
    }

    public static String seatLock(UUID eventId, long seatId) {
        ValidationUtils.requireNonNegative(seatId, "seatId");
        return seatLock(eventId, Long.toString(seatId));
    }

    public static String seatLock(UUID eventId, String seatId) {
        ValidationUtils.requireNonNull(eventId, "eventId");
        String normalizedSeatId = ValidationUtils.requireSeatId(seatId);
        return "event:%s:seat:%s".formatted(eventId, normalizedSeatId);
    }

    public static String seatLockPattern(UUID eventId) {
        ValidationUtils.requireNonNull(eventId, "eventId");
        return "event:%s:seat:*".formatted(eventId);
    }

    public static String waitlist(UUID eventId) {
        ValidationUtils.requireNonNull(eventId, "eventId");
        return "waitlist:%s".formatted(eventId);
    }
}
