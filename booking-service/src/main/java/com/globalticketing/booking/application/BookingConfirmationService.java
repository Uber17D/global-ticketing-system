package com.globalticketing.booking.application;

import java.time.Duration;
import java.time.Instant;

import com.globalticketing.booking.domain.BookingEntity;
import com.globalticketing.booking.domain.BookingSeatEntity;
import com.globalticketing.booking.infrastructure.kafka.BookingKafkaProducer;
import com.globalticketing.booking.metrics.BookingMetrics;
import com.globalticketing.booking.repository.BookingRepository;
import com.globalticketing.booking.repository.BookingSeatRepository;
import com.globalticketing.common.EventEnvelope;
import com.globalticketing.common.domain.BookingStatus;
import com.globalticketing.common.error.ResourceNotFoundException;
import com.globalticketing.common.event.BookingConfirmedEvent;
import com.globalticketing.common.event.BookingRequestedEvent;
import com.globalticketing.common.event.EventTypes;
import com.globalticketing.common.messaging.KafkaTopics;
import com.globalticketing.common.web.CorrelationId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingConfirmationService {

    private static final Logger log = LoggerFactory.getLogger(BookingConfirmationService.class);

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository seatRepository;
    private final BookingFactory bookingFactory;
    private final SeatLockService seatLockService;
    private final BookingKafkaProducer kafkaProducer;
    private final BookingMetrics bookingMetrics;

    public BookingConfirmationService(
            BookingRepository bookingRepository,
            BookingSeatRepository seatRepository,
            BookingFactory bookingFactory,
            SeatLockService seatLockService,
            BookingKafkaProducer kafkaProducer,
            BookingMetrics bookingMetrics
    ) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.bookingFactory = bookingFactory;
        this.seatLockService = seatLockService;
        this.kafkaProducer = kafkaProducer;
        this.bookingMetrics = bookingMetrics;
    }

    @Transactional
    public void confirmBooking(EventEnvelope<BookingRequestedEvent> envelope) {
        BookingRequestedEvent event = envelope.payload();
        bookingMetrics.recordConsumerLag(Duration.between(envelope.occurredAt(), Instant.now()));

        BookingEntity booking = bookingRepository.findById(event.bookingId())
                .orElseGet(() -> bookingFactory.requested(event));
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            log.info("Booking {} is already confirmed", booking.getId());
            return;
        }

        BookingSeatEntity seat = seatRepository.findByEventIdAndSeatNumber(event.eventId(), event.seatId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seat " + event.seatId() + " not found for event " + event.eventId()
                ));

        boolean anotherBookingConfirmed = bookingRepository
                .findByEventIdAndSeatIdAndStatus(event.eventId(), event.seatId(), BookingStatus.CONFIRMED)
                .filter(existing -> !existing.getId().equals(event.bookingId()))
                .isPresent();
        if (anotherBookingConfirmed) {
            booking.fail("Seat already confirmed by another booking");
            bookingRepository.save(booking);
            bookingMetrics.incrementBookingFailure();
            return;
        }

        boolean redisConfirmed = seatLockService.confirmBooking(seat, event.bookingId());
        if (!redisConfirmed) {
            booking.fail("Seat lock expired before booking confirmation");
            bookingRepository.save(booking);
            bookingMetrics.incrementBookingFailure();
            return;
        }

        Instant confirmedAt = Instant.now();
        booking.confirm(event.paymentId(), confirmedAt);
        BookingEntity confirmed = bookingRepository.saveAndFlush(booking);
        bookingMetrics.incrementBookingSuccess();

        BookingConfirmedEvent confirmedEvent = new BookingConfirmedEvent(
                confirmed.getId(),
                confirmed.getEventId(),
                confirmed.getSeatId(),
                confirmed.getUserId(),
                confirmed.getPaymentId(),
                confirmedAt
        );
        kafkaProducer.publish(
                KafkaTopics.BOOKING_CONFIRMED,
                confirmed.getId().toString(),
                EventEnvelope.now(EventTypes.BOOKING_CONFIRMED, CorrelationId.currentOrNew(), confirmedEvent)
        );
    }
}
