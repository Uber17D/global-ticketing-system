package com.globalticketing.booking.infrastructure.kafka;

import com.globalticketing.common.EventEnvelope;
import com.globalticketing.common.messaging.KafkaTopics;
import com.globalticketing.common.validation.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class BookingKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(BookingKafkaProducer.class);

    private final KafkaTemplate<Object, Object> kafkaTemplate;

    public BookingKafkaProducer(KafkaTemplate<Object, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(String topic, String key, EventEnvelope<?> envelope) {
        String normalizedTopic = ValidationUtils.requireNonBlank(topic, "topic");
        if (!KafkaTopics.isManagedTopic(normalizedTopic)) {
            throw new IllegalArgumentException("Topic is not managed by the ticketing platform: " + normalizedTopic);
        }
        String normalizedKey = ValidationUtils.requireNonBlank(key, "key");
        ValidationUtils.requireNonNull(envelope, "envelope");
        kafkaTemplate.send(normalizedTopic, normalizedKey, envelope)
                .whenComplete((result, exception) -> {
                    if (exception == null) {
                        log.info("Published event {} to topic {}", envelope.eventId(), normalizedTopic);
                    } else {
                        log.error("Failed to publish event {} to topic {}", envelope.eventId(), normalizedTopic, exception);
                    }
                });
    }
}
