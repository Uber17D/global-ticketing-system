package com.globalticketing.payment.application;

import java.time.Duration;
import java.time.Instant;

import com.globalticketing.common.EventEnvelope;
import com.globalticketing.common.domain.Money;
import com.globalticketing.common.domain.PaymentStatus;
import com.globalticketing.common.event.PaymentFailedEvent;
import com.globalticketing.common.event.PaymentSuccessEvent;
import com.globalticketing.payment.domain.PaymentEntity;
import com.globalticketing.payment.metrics.PaymentMetrics;
import com.globalticketing.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentLedgerService {

    private final PaymentRepository paymentRepository;
    private final PaymentMetrics paymentMetrics;

    public PaymentLedgerService(PaymentRepository paymentRepository, PaymentMetrics paymentMetrics) {
        this.paymentRepository = paymentRepository;
        this.paymentMetrics = paymentMetrics;
    }

    @Transactional
    public PaymentEntity recordSuccess(EventEnvelope<PaymentSuccessEvent> envelope) {
        PaymentSuccessEvent event = envelope.payload();
        paymentMetrics.recordConsumerLag(Duration.between(envelope.occurredAt(), Instant.now()));
        PaymentEntity payment = paymentRepository.findById(event.paymentId())
                .orElseGet(() -> newPayment(
                        event.paymentId(),
                        event.bookingId(),
                        event.eventId(),
                        event.userId(),
                        event.amount(),
                        "EXT-" + event.paymentId(),
                        envelope.occurredAt()
                ));
        payment.succeed(event.paidAt());
        paymentMetrics.incrementSuccess();
        return paymentRepository.save(payment);
    }

    @Transactional
    public PaymentEntity recordFailure(EventEnvelope<PaymentFailedEvent> envelope) {
        PaymentFailedEvent event = envelope.payload();
        paymentMetrics.recordConsumerLag(Duration.between(envelope.occurredAt(), Instant.now()));
        PaymentEntity payment = paymentRepository.findById(event.paymentId())
                .orElseGet(() -> newPayment(
                        event.paymentId(),
                        event.bookingId(),
                        event.eventId(),
                        event.userId(),
                        event.amount(),
                        "EXT-" + event.paymentId(),
                        envelope.occurredAt()
                ));
        payment.fail(event.reason(), event.failedAt());
        paymentMetrics.incrementFailure();
        return paymentRepository.save(payment);
    }

    private PaymentEntity newPayment(
            java.util.UUID paymentId,
            java.util.UUID bookingId,
            java.util.UUID eventId,
            java.util.UUID userId,
            Money amount,
            String providerReference,
            Instant requestedAt
    ) {
        return PaymentEntity.builder()
                .id(paymentId)
                .bookingId(bookingId)
                .eventId(eventId)
                .userId(userId)
                .status(PaymentStatus.PENDING)
                .money(amount)
                .providerReference(providerReference)
                .requestedAt(requestedAt)
                .build();
    }
}
