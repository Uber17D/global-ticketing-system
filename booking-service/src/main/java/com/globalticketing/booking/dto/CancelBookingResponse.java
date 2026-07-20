package com.globalticketing.booking.dto;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.BookingStatus;

public record CancelBookingResponse(
        UUID bookingId,
        UUID eventId,
        String seatId,
        BookingStatus status,
        Instant cancelledAt
) {
}
