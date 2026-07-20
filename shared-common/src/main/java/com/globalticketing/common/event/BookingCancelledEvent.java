package com.globalticketing.common.event;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.validation.ValidationUtils;

public record BookingCancelledEvent(
        UUID bookingId,
        UUID eventId,
        String seatId,
        UUID userId,
        String reason,
        Instant cancelledAt
) {

    public BookingCancelledEvent {
        ValidationUtils.requireNonNull(bookingId, "bookingId");
        ValidationUtils.requireNonNull(eventId, "eventId");
        seatId = ValidationUtils.requireSeatId(seatId);
        ValidationUtils.requireNonNull(userId, "userId");
        reason = ValidationUtils.requireNonBlank(reason, "reason");
        ValidationUtils.requireNonNull(cancelledAt, "cancelledAt");
    }
}
