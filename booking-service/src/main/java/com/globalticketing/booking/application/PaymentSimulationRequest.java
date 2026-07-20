package com.globalticketing.booking.application;

import java.util.UUID;

import com.globalticketing.common.domain.Money;

public record PaymentSimulationRequest(
        UUID bookingId,
        UUID eventId,
        String seatId,
        UUID userId,
        Money amount,
        boolean forceFailure
) {
}
