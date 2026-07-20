package com.globalticketing.payment.application;

public record PaymentSimulationResult(
        boolean approved,
        String failureReason,
        String providerReference
) {

    public static PaymentSimulationResult approved(String providerReference) {
        return new PaymentSimulationResult(true, null, providerReference);
    }

    public static PaymentSimulationResult declined(String reason, String providerReference) {
        return new PaymentSimulationResult(false, reason, providerReference);
    }
}
