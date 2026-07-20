package com.globalticketing.common.event;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.validation.ValidationUtils;

public record BookingConfirmedEvent(
        UUID bookingId,
        UUID eventId,
        String seatId,
        UUID userId,
        UUID paymentId,
        Instant confirmedAt
) {

    public BookingConfirmedEvent {
        ValidationUtils.requireNonNull(bookingId, "bookingId");
        ValidationUtils.requireNonNull(eventId, "eventId");
        seatId = ValidationUtils.requireSeatId(seatId);
        ValidationUtils.requireNonNull(userId, "userId");
        ValidationUtils.requireNonNull(paymentId, "paymentId");
        ValidationUtils.requireNonNull(confirmedAt, "confirmedAt");
    }
}
