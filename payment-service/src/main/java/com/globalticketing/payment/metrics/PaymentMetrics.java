package com.globalticketing.payment.metrics;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicLong;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class PaymentMetrics {

    private final Timer paymentLatency;
    private final Counter paymentSuccessRate;
    private final Counter paymentFailureRate;
    private final AtomicLong consumerLag = new AtomicLong();

    public PaymentMetrics(MeterRegistry meterRegistry) {
        this.paymentLatency = Timer.builder("payment_latency")
                .description("Latency for payment simulation and persistence")
                .publishPercentileHistogram()
                .register(meterRegistry);
        this.paymentSuccessRate = Counter.builder("payment_success_rate")
                .description("Successful payments")
                .register(meterRegistry);
        this.paymentFailureRate = Counter.builder("payment_failure_rate")
                .description("Failed payments")
                .register(meterRegistry);
        meterRegistry.gauge("consumer_lag", consumerLag);
    }

    public <T> T recordPayment(Callable<T> callable) {
        try {
            return paymentLatency.recordCallable(callable);
        } catch (Exception exception) {
            throw new IllegalStateException("Payment operation failed unexpectedly", exception);
        }
    }

    public void incrementSuccess() {
        paymentSuccessRate.increment();
    }

    public void incrementFailure() {
        paymentFailureRate.increment();
    }

    public void recordConsumerLag(Duration lag) {
        consumerLag.set(Math.max(0L, lag.toMillis()));
    }
}
