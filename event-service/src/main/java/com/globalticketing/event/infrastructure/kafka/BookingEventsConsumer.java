package com.globalticketing.event.infrastructure.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.globalticketing.common.EventEnvelope;
import com.globalticketing.common.event.BookingCancelledEvent;
import com.globalticketing.common.event.BookingConfirmedEvent;
import com.globalticketing.common.messaging.KafkaTopics;
import com.globalticketing.event.application.SeatInventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BookingEventsConsumer {

    private static final Logger log = LoggerFactory.getLogger(BookingEventsConsumer.class);
    private static final TypeReference<EventEnvelope<BookingConfirmedEvent>> BOOKING_CONFIRMED_TYPE =
            new TypeReference<>() {
            };
    private static final TypeReference<EventEnvelope<BookingCancelledEvent>> BOOKING_CANCELLED_TYPE =
            new TypeReference<>() {
            };

    private final ObjectMapper objectMapper;
    private final SeatInventoryService seatInventoryService;

    public BookingEventsConsumer(ObjectMapper objectMapper, SeatInventoryService seatInventoryService) {
        this.objectMapper = objectMapper;
        this.seatInventoryService = seatInventoryService;
    }

    @KafkaListener(topics = KafkaTopics.BOOKING_CONFIRMED, groupId = "${app.kafka.consumer-group}")
    public void onBookingConfirmed(String message) {
        EventEnvelope<BookingConfirmedEvent> envelope = read(message, BOOKING_CONFIRMED_TYPE);
        BookingConfirmedEvent event = envelope.payload();
        seatInventoryService.markSeatBooked(event.eventId(), event.seatId());
        log.info("Consumed booking confirmed event {}", envelope.eventId());
    }

    @KafkaListener(topics = KafkaTopics.BOOKING_CANCELLED, groupId = "${app.kafka.consumer-group}")
    public void onBookingCancelled(String message) {
        EventEnvelope<BookingCancelledEvent> envelope = read(message, BOOKING_CANCELLED_TYPE);
        BookingCancelledEvent event = envelope.payload();
        seatInventoryService.markSeatAvailable(event.eventId(), event.seatId());
        log.info("Consumed booking cancelled event {}", envelope.eventId());
    }

    private <T> T read(String message, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(message, typeReference);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to deserialize Kafka message", exception);
        }
    }
}
