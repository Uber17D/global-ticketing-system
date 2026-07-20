package com.globalticketing.booking.dto;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.booking.domain.WaitlistStatus;

public record WaitlistResponse(
        UUID waitlistId,
        UUID eventId,
        UUID userId,
        String requestedSeatId,
        long position,
        WaitlistStatus status,
        Instant requestedAt
) {
}
