package com.globalticketing.payment.infrastructure.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.globalticketing.common.EventEnvelope;
import com.globalticketing.common.event.PaymentFailedEvent;
import com.globalticketing.common.event.PaymentSuccessEvent;
import com.globalticketing.common.messaging.KafkaTopics;
import com.globalticketing.payment.application.PaymentLedgerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventsConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventsConsumer.class);
    private static final TypeReference<EventEnvelope<PaymentSuccessEvent>> PAYMENT_SUCCESS_TYPE =
            new TypeReference<>() {
            };
    private static final TypeReference<EventEnvelope<PaymentFailedEvent>> PAYMENT_FAILED_TYPE =
            new TypeReference<>() {
            };

    private final ObjectMapper objectMapper;
    private final PaymentLedgerService paymentLedgerService;

    public PaymentEventsConsumer(ObjectMapper objectMapper, PaymentLedgerService paymentLedgerService) {
        this.objectMapper = objectMapper;
        this.paymentLedgerService = paymentLedgerService;
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_SUCCESS, groupId = "${app.kafka.consumer-group}")
    public void onPaymentSuccess(String message) {
        EventEnvelope<PaymentSuccessEvent> envelope = read(message, PAYMENT_SUCCESS_TYPE);
        paymentLedgerService.recordSuccess(envelope);
        log.info("Consumed payment success event {}", envelope.eventId());
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_FAILED, groupId = "${app.kafka.consumer-group}")
    public void onPaymentFailure(String message) {
        EventEnvelope<PaymentFailedEvent> envelope = read(message, PAYMENT_FAILED_TYPE);
        paymentLedgerService.recordFailure(envelope);
        log.info("Consumed payment failed event {}", envelope.eventId());
    }

    private <T> T read(String message, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(message, typeReference);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to deserialize payment event", exception);
        }
    }
}
