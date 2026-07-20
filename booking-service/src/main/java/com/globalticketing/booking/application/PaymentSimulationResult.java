package com.globalticketing.booking.application;

import java.util.UUID;

public record PaymentSimulationResult(
        UUID paymentId,
        boolean approved,
        String declineReason
) {

    public static PaymentSimulationResult approved(UUID paymentId) {
        return new PaymentSimulationResult(paymentId, true, null);
    }

    public static PaymentSimulationResult declined(UUID paymentId, String reason) {
        return new PaymentSimulationResult(paymentId, false, reason);
    }
}
