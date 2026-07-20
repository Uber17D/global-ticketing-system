package com.globalticketing.common;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.validation.ValidationUtils;

public record EventEnvelope<T>(
        UUID eventId,
        String eventType,
        String correlationId,
        Instant occurredAt,
        T payload
) {

    public EventEnvelope {
        ValidationUtils.requireNonNull(eventId, "eventId");
        eventType = ValidationUtils.requireNonBlank(eventType, "eventType");
        CorrelationConstants.requireValidCorrelationId(correlationId);
        ValidationUtils.requireNonNull(occurredAt, "occurredAt");
        ValidationUtils.requireNonNull(payload, "payload");
    }

    public static <T> EventEnvelope<T> now(String eventType, String correlationId, T payload) {
        return new EventEnvelope<>(UUID.randomUUID(), eventType, correlationId, Instant.now(), payload);
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public static final class Builder<T> {
        private UUID eventId = UUID.randomUUID();
        private String eventType;
        private String correlationId;
        private Instant occurredAt = Instant.now();
        private T payload;

        private Builder() {
        }

        public Builder<T> eventId(UUID eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder<T> eventType(String eventType) {
            this.eventType = eventType;
            return this;
        }

        public Builder<T> correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        public Builder<T> occurredAt(Instant occurredAt) {
            this.occurredAt = occurredAt;
            return this;
        }

        public Builder<T> payload(T payload) {
            this.payload = payload;
            return this;
        }

        public EventEnvelope<T> build() {
            return new EventEnvelope<>(eventId, eventType, correlationId, occurredAt, payload);
        }
    }
}
