package com.globalticketing.booking.metrics;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class BookingMetrics {

    private final Timer seatLockLatency;
    private final Timer paymentLatency;
    private final Counter bookingSuccessRate;
    private final Counter bookingFailureRate;
    private final AtomicLong consumerLag = new AtomicLong();

    public BookingMetrics(MeterRegistry meterRegistry) {
        this.seatLockLatency = Timer.builder("seat_lock_latency")
                .description("Latency for atomic Redis seat lock operations")
                .publishPercentileHistogram()
                .register(meterRegistry);
        this.paymentLatency = Timer.builder("payment_latency")
                .description("Latency for payment simulation")
                .publishPercentileHistogram()
                .register(meterRegistry);
        this.bookingSuccessRate = Counter.builder("booking_success_rate")
                .description("Successful booking confirmations")
                .register(meterRegistry);
        this.bookingFailureRate = Counter.builder("booking_failure_rate")
                .description("Failed booking attempts")
                .register(meterRegistry);
        meterRegistry.gauge("consumer_lag", consumerLag);
    }

    public <T> T recordSeatLock(Supplier<T> supplier) {
        return seatLockLatency.record(supplier);
    }

    public <T> T recordPayment(Callable<T> callable) {
        try {
            return paymentLatency.recordCallable(callable);
        } catch (Exception exception) {
            throw new IllegalStateException("Payment simulation failed unexpectedly", exception);
        }
    }

    public void incrementBookingSuccess() {
        bookingSuccessRate.increment();
    }

    public void incrementBookingFailure() {
        bookingFailureRate.increment();
    }

    public void recordConsumerLag(Duration lag) {
        consumerLag.set(Math.max(0L, lag.toMillis()));
    }
}
