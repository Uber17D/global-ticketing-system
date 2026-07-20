package com.globalticketing.common.event;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.Money;
import com.globalticketing.common.validation.ValidationUtils;

public record BookingRequestedEvent(
        UUID bookingId,
        UUID eventId,
        String seatId,
        UUID userId,
        Money amount,
        UUID paymentId,
        Instant requestedAt
) {

    public BookingRequestedEvent(
            UUID bookingId,
            UUID eventId,
            String seatId,
            UUID userId,
            Money amount,
            Instant requestedAt
    ) {
        this(bookingId, eventId, seatId, userId, amount, UUID.randomUUID(), requestedAt);
    }

    public BookingRequestedEvent {
        ValidationUtils.requireNonNull(bookingId, "bookingId");
        ValidationUtils.requireNonNull(eventId, "eventId");
        seatId = ValidationUtils.requireSeatId(seatId);
        ValidationUtils.requireNonNull(userId, "userId");
        ValidationUtils.requireNonNull(amount, "amount");
        ValidationUtils.requireNonNull(paymentId, "paymentId");
        ValidationUtils.requireNonNull(requestedAt, "requestedAt");
    }
}
