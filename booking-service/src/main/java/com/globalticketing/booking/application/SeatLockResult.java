package com.globalticketing.booking.application;

import java.time.Instant;

public record SeatLockResult(
        SeatLockOutcome outcome,
        String lockToken,
        Instant expiresAt
) {

    public boolean locked() {
        return outcome == SeatLockOutcome.LOCKED;
    }
}
