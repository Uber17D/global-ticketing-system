package com.globalticketing.payment.application;

import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class DeterministicPaymentSimulationStrategy implements PaymentSimulationStrategy {

    @Override
    public PaymentSimulationResult simulate(PaymentSimulationCommand command) {
        String providerReference = "SIM-" + UUID.randomUUID();
        if (command.simulateFailure()) {
            return PaymentSimulationResult.declined("Simulated payment failure", providerReference);
        }
        return PaymentSimulationResult.approved(providerReference);
    }
}
