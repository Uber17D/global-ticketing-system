package com.globalticketing.booking.infrastructure.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.globalticketing.booking.application.BookingConfirmationService;
import com.globalticketing.common.EventEnvelope;
import com.globalticketing.common.event.BookingRequestedEvent;
import com.globalticketing.common.messaging.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BookingRequestedConsumer {

    private static final Logger log = LoggerFactory.getLogger(BookingRequestedConsumer.class);
    private static final TypeReference<EventEnvelope<BookingRequestedEvent>> BOOKING_REQUESTED_TYPE =
            new TypeReference<>() {
            };

    private final ObjectMapper objectMapper;
    private final BookingConfirmationService bookingConfirmationService;

    public BookingRequestedConsumer(ObjectMapper objectMapper, BookingConfirmationService bookingConfirmationService) {
        this.objectMapper = objectMapper;
        this.bookingConfirmationService = bookingConfirmationService;
    }

    @KafkaListener(topics = KafkaTopics.BOOKING_REQUESTED, groupId = "${app.kafka.consumer-group}")
    public void onBookingRequested(String message) {
        EventEnvelope<BookingRequestedEvent> envelope = read(message);
        bookingConfirmationService.confirmBooking(envelope);
        log.info("Consumed booking requested event {}", envelope.eventId());
    }

    private EventEnvelope<BookingRequestedEvent> read(String message) {
        try {
            return objectMapper.readValue(message, BOOKING_REQUESTED_TYPE);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to deserialize booking-requested message", exception);
        }
    }
}
