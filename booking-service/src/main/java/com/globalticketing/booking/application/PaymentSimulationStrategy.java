package com.globalticketing.booking.application;

public interface PaymentSimulationStrategy {

    PaymentSimulationResult simulate(PaymentSimulationRequest request);
}
