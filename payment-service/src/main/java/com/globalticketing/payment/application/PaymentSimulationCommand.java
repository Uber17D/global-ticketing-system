package com.globalticketing.payment.application;

import java.util.UUID;

import com.globalticketing.common.domain.Money;

public record PaymentSimulationCommand(
        UUID bookingId,
        UUID eventId,
        UUID userId,
        Money amount,
        boolean simulateFailure
) {
}
