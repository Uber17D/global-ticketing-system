package com.globalticketing.payment.application;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.EventEnvelope;
import com.globalticketing.common.domain.Money;
import com.globalticketing.common.event.EventTypes;
import com.globalticketing.common.event.PaymentFailedEvent;
import com.globalticketing.common.event.PaymentSuccessEvent;
import com.globalticketing.common.messaging.KafkaTopics;
import com.globalticketing.common.web.CorrelationId;
import com.globalticketing.payment.domain.PaymentEntity;
import com.globalticketing.payment.dto.PaymentRequest;
import com.globalticketing.payment.dto.PaymentResponse;
import com.globalticketing.payment.infrastructure.kafka.PaymentKafkaProducer;
import com.globalticketing.payment.mapper.PaymentMapper;
import com.globalticketing.payment.metrics.PaymentMetrics;
import com.globalticketing.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentApplicationService {

    private final PaymentRepository paymentRepository;
    private final PaymentSimulationStrategy paymentSimulationStrategy;
    private final PaymentKafkaProducer kafkaProducer;
    private final PaymentMapper paymentMapper;
    private final PaymentMetrics paymentMetrics;

    public PaymentApplicationService(
            PaymentRepository paymentRepository,
            PaymentSimulationStrategy paymentSimulationStrategy,
            PaymentKafkaProducer kafkaProducer,
            PaymentMapper paymentMapper,
            PaymentMetrics paymentMetrics
    ) {
        this.paymentRepository = paymentRepository;
        this.paymentSimulationStrategy = paymentSimulationStrategy;
        this.kafkaProducer = kafkaProducer;
        this.paymentMapper = paymentMapper;
        this.paymentMetrics = paymentMetrics;
    }

    @Transactional
    public PaymentResponse simulate(PaymentRequest request) {
        PaymentEntity existing = paymentRepository.findByBookingId(request.bookingId()).orElse(null);
        if (existing != null) {
            return paymentMapper.toResponse(existing);
        }

        Money amount = Money.of(request.amount(), request.currency());
        PaymentSimulationCommand command = new PaymentSimulationCommand(
                request.bookingId(),
                request.eventId(),
                request.userId(),
                amount,
                request.simulateFailure()
        );
        PaymentSimulationResult result = paymentMetrics.recordPayment(() -> paymentSimulationStrategy.simulate(command));
        UUID paymentId = UUID.randomUUID();
        Instant requestedAt = Instant.now();
        PaymentEntity payment = PaymentEntity.builder()
                .id(paymentId)
                .bookingId(request.bookingId())
                .eventId(request.eventId())
                .userId(request.userId())
                .money(amount)
                .providerReference(result.providerReference())
                .requestedAt(requestedAt)
                .build();

        if (result.approved()) {
            Instant paidAt = Instant.now();
            payment.succeed(paidAt);
            paymentMetrics.incrementSuccess();
            publishSuccess(payment, paidAt);
        } else {
            Instant failedAt = Instant.now();
            payment.fail(result.failureReason(), failedAt);
            paymentMetrics.incrementFailure();
            publishFailure(payment, failedAt);
        }
        return paymentMapper.toResponse(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(UUID paymentId) {
        return paymentRepository.findById(paymentId)
                .map(paymentMapper::toResponse)
                .orElseThrow(() -> com.globalticketing.common.error.ResourceNotFoundException.forId("Payment", paymentId));
    }

    private void publishSuccess(PaymentEntity payment, Instant paidAt) {
        PaymentSuccessEvent event = new PaymentSuccessEvent(
                payment.getId(),
                payment.getBookingId(),
                payment.getEventId(),
                payment.getUserId(),
                payment.getMoney(),
                paidAt
        );
        kafkaProducer.publish(
                KafkaTopics.PAYMENT_SUCCESS,
                payment.getBookingId().toString(),
                EventEnvelope.now(EventTypes.PAYMENT_SUCCESS, CorrelationId.currentOrNew(), event)
        );
    }

    private void publishFailure(PaymentEntity payment, Instant failedAt) {
        PaymentFailedEvent event = new PaymentFailedEvent(
                payment.getId(),
                payment.getBookingId(),
                payment.getEventId(),
                payment.getUserId(),
                payment.getMoney(),
                payment.getFailureReason(),
                failedAt
        );
        kafkaProducer.publish(
                KafkaTopics.PAYMENT_FAILED,
                payment.getBookingId().toString(),
                EventEnvelope.now(EventTypes.PAYMENT_FAILED, CorrelationId.currentOrNew(), event)
        );
    }
}
