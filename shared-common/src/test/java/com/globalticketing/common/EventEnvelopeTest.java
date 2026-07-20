package com.globalticketing.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class EventEnvelopeTest {

    @Test
    void builderCreatesValidEnvelope() {
        UUID eventId = UUID.randomUUID();
        Instant occurredAt = Instant.parse("2026-06-27T09:00:00Z");

        EventEnvelope<String> envelope = EventEnvelope.<String>builder()
                .eventId(eventId)
                .eventType("booking.requested")
                .correlationId("correlation-123")
                .occurredAt(occurredAt)
                .payload("payload")
                .build();

        assertThat(envelope.eventId()).isEqualTo(eventId);
        assertThat(envelope.eventType()).isEqualTo("booking.requested");
        assertThat(envelope.correlationId()).isEqualTo("correlation-123");
        assertThat(envelope.occurredAt()).isEqualTo(occurredAt);
        assertThat(envelope.payload()).isEqualTo("payload");
    }

    @Test
    void rejectsBlankEventType() {
        assertThatThrownBy(() -> EventEnvelope.now(" ", "correlation-123", "payload"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("eventType");
    }
}
