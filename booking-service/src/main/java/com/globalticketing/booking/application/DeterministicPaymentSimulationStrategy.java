package com.globalticketing.booking.application;

import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class DeterministicPaymentSimulationStrategy implements PaymentSimulationStrategy {

    @Override
    public PaymentSimulationResult simulate(PaymentSimulationRequest request) {
        UUID paymentId = UUID.randomUUID();
        if (request.forceFailure()) {
            return PaymentSimulationResult.declined(paymentId, "Simulated payment failure");
        }
        return PaymentSimulationResult.approved(paymentId);
    }
}
