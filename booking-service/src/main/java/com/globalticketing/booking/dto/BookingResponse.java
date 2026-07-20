package com.globalticketing.booking.dto;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.BookingStatus;
import com.globalticketing.common.domain.Money;

public record BookingResponse(
        UUID bookingId,
        UUID eventId,
        String seatId,
        UUID userId,
        UUID paymentId,
        BookingStatus status,
        Money amount,
        Instant requestedAt,
        Instant confirmedAt,
        Instant cancelledAt,
        Instant expiresAt,
        String failureReason,
        String cancellationReason
) {
}
