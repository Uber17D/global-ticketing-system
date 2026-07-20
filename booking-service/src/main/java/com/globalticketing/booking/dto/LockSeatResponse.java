package com.globalticketing.booking.dto;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.SeatStatus;

public record LockSeatResponse(
        UUID eventId,
        String seatId,
        UUID userId,
        SeatStatus status,
        String lockToken,
        Instant expiresAt
) {
}
