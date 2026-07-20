package com.globalticketing.booking.dto;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.BookingStatus;
import com.globalticketing.common.domain.Money;

public record BookSeatResponse(
        UUID bookingId,
        UUID paymentId,
        UUID eventId,
        String seatId,
        UUID userId,
        BookingStatus status,
        Money amount,
        Instant requestedAt,
        String message
) {
}
