package com.globalticketing.payment.application;

public interface PaymentSimulationStrategy {

    PaymentSimulationResult simulate(PaymentSimulationCommand command);
}
