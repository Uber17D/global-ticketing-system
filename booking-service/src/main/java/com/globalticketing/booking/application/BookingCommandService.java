package com.globalticketing.booking.application;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.booking.domain.BookingEntity;
import com.globalticketing.booking.domain.BookingSeatEntity;
import com.globalticketing.booking.dto.BookSeatRequest;
import com.globalticketing.booking.dto.BookSeatResponse;
import com.globalticketing.booking.dto.CancelBookingRequest;
import com.globalticketing.booking.dto.CancelBookingResponse;
import com.globalticketing.booking.dto.LockSeatRequest;
import com.globalticketing.booking.dto.LockSeatResponse;
import com.globalticketing.booking.infrastructure.kafka.BookingKafkaProducer;
import com.globalticketing.booking.mapper.BookingMapper;
import com.globalticketing.booking.metrics.BookingMetrics;
import com.globalticketing.booking.repository.BookingRepository;
import com.globalticketing.booking.repository.BookingSeatRepository;
import com.globalticketing.common.EventEnvelope;
import com.globalticketing.common.domain.BookingStatus;
import com.globalticketing.common.domain.Money;
import com.globalticketing.common.domain.SeatStatus;
import com.globalticketing.common.error.BadRequestException;
import com.globalticketing.common.error.ErrorCode;
import com.globalticketing.common.error.PaymentDeclinedException;
import com.globalticketing.common.error.ResourceNotFoundException;
import com.globalticketing.common.error.SeatUnavailableException;
import com.globalticketing.common.event.BookingCancelledEvent;
import com.globalticketing.common.event.BookingRequestedEvent;
import com.globalticketing.common.event.EventTypes;
import com.globalticketing.common.event.PaymentFailedEvent;
import com.globalticketing.common.event.PaymentSuccessEvent;
import com.globalticketing.common.messaging.KafkaTopics;
import com.globalticketing.common.web.CorrelationId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingCommandService {

    private final BookingSeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final SeatLockService seatLockService;
    private final PaymentSimulationStrategy paymentSimulationStrategy;
    private final BookingKafkaProducer kafkaProducer;
    private final BookingMapper bookingMapper;
    private final BookingMetrics bookingMetrics;

    public BookingCommandService(
            BookingSeatRepository seatRepository,
            BookingRepository bookingRepository,
            SeatLockService seatLockService,
            PaymentSimulationStrategy paymentSimulationStrategy,
            BookingKafkaProducer kafkaProducer,
            BookingMapper bookingMapper,
            BookingMetrics bookingMetrics
    ) {
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.seatLockService = seatLockService;
        this.paymentSimulationStrategy = paymentSimulationStrategy;
        this.kafkaProducer = kafkaProducer;
        this.bookingMapper = bookingMapper;
        this.bookingMetrics = bookingMetrics;
    }

    public LockSeatResponse lockSeat(LockSeatRequest request) {
        BookingSeatEntity seat = findSeat(request.eventId(), request.seatId());
        SeatLockResult lockResult = bookingMetrics.recordSeatLock(() -> seatLockService.lockSeat(seat, request.userId()));
        if (!lockResult.locked()) {
            bookingMetrics.incrementBookingFailure();
            throw seatUnavailable(lockResult.outcome(), request.eventId(), request.seatId());
        }
        return new LockSeatResponse(
                request.eventId(),
                request.seatId(),
                request.userId(),
                SeatStatus.LOCKED,
                lockResult.lockToken(),
                lockResult.expiresAt()
        );
    }

    public BookSeatResponse book(BookSeatRequest request) {
        BookingSeatEntity seat = findSeat(request.eventId(), request.seatId());
        UUID bookingId = UUID.randomUUID();
        Money amount = Money.of(seat.getPriceAmount(), seat.getCurrency());
        Instant requestedAt = Instant.now();

        SeatLockResult lockResult = bookingMetrics.recordSeatLock(() ->
                seatLockService.reserveForBooking(seat, bookingId, request.lockToken()));
        if (!lockResult.locked()) {
            bookingMetrics.incrementBookingFailure();
            throw seatUnavailable(lockResult.outcome(), request.eventId(), request.seatId());
        }

        PaymentSimulationRequest paymentRequest = new PaymentSimulationRequest(
                bookingId,
                request.eventId(),
                request.seatId(),
                request.userId(),
                amount,
                request.simulatePaymentFailure()
        );
        PaymentSimulationResult paymentResult = bookingMetrics.recordPayment(() ->
                paymentSimulationStrategy.simulate(paymentRequest));

        if (!paymentResult.approved()) {
            seatLockService.releaseBooking(seat, bookingId);
            publishPaymentFailed(paymentRequest, paymentResult);
            bookingMetrics.incrementBookingFailure();
            throw new PaymentDeclinedException(paymentResult.declineReason());
        }

        publishPaymentSuccess(paymentRequest, paymentResult);
        BookingRequestedEvent bookingRequested = new BookingRequestedEvent(
                bookingId,
                request.eventId(),
                request.seatId(),
                request.userId(),
                amount,
                paymentResult.paymentId(),
                requestedAt
        );
        kafkaProducer.publish(
                KafkaTopics.BOOKING_REQUESTED,
                bookingId.toString(),
                EventEnvelope.now(EventTypes.BOOKING_REQUESTED, CorrelationId.currentOrNew(), bookingRequested)
        );
        return bookingMapper.toBookSeatResponse(
                bookingId,
                paymentResult.paymentId(),
                request.eventId(),
                request.seatId(),
                request.userId(),
                amount,
                requestedAt
        );
    }

    @Transactional
    public CancelBookingResponse cancel(CancelBookingRequest request) {
        BookingEntity booking = bookingRepository.findById(request.bookingId())
                .orElseThrow(() -> ResourceNotFoundException.forId("Booking", request.bookingId()));
        if (!booking.getUserId().equals(request.userId())) {
            throw new BadRequestException("Booking does not belong to the supplied user");
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED && booking.getStatus() != BookingStatus.REQUESTED) {
            throw new BadRequestException("Only requested or confirmed bookings can be cancelled");
        }

        BookingSeatEntity seat = findSeat(booking.getEventId(), booking.getSeatId());
        Instant cancelledAt = Instant.now();
        booking.cancel(request.reason(), cancelledAt);
        seatLockService.releaseBooking(seat, booking.getId());
        BookingEntity saved = bookingRepository.save(booking);

        BookingCancelledEvent cancelledEvent = new BookingCancelledEvent(
                saved.getId(),
                saved.getEventId(),
                saved.getSeatId(),
                saved.getUserId(),
                request.reason(),
                cancelledAt
        );
        kafkaProducer.publish(
                KafkaTopics.BOOKING_CANCELLED,
                saved.getId().toString(),
                EventEnvelope.now(EventTypes.BOOKING_CANCELLED, CorrelationId.currentOrNew(), cancelledEvent)
        );
        return bookingMapper.toCancelBookingResponse(saved);
    }

    private BookingSeatEntity findSeat(UUID eventId, String seatId) {
        return seatRepository.findByEventIdAndSeatNumber(eventId, seatId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seat " + seatId + " not found for event " + eventId
                ));
    }

    private SeatUnavailableException seatUnavailable(SeatLockOutcome outcome, UUID eventId, String seatId) {
        String message = switch (outcome) {
            case ALREADY_BOOKED -> "Seat " + seatId + " is already booked for event " + eventId;
            case ALREADY_LOCKED, LOCK_NOT_OWNED -> "Seat " + seatId + " is locked by another booking request";
            case LOCKED -> "Seat " + seatId + " lock failed unexpectedly";
        };
        return new SeatUnavailableException(message);
    }

    private void publishPaymentSuccess(PaymentSimulationRequest request, PaymentSimulationResult result) {
        PaymentSuccessEvent event = new PaymentSuccessEvent(
                result.paymentId(),
                request.bookingId(),
                request.eventId(),
                request.userId(),
                request.amount(),
                Instant.now()
        );
        kafkaProducer.publish(
                KafkaTopics.PAYMENT_SUCCESS,
                request.bookingId().toString(),
                EventEnvelope.now(EventTypes.PAYMENT_SUCCESS, CorrelationId.currentOrNew(), event)
        );
    }

    private void publishPaymentFailed(PaymentSimulationRequest request, PaymentSimulationResult result) {
        PaymentFailedEvent event = new PaymentFailedEvent(
                result.paymentId(),
                request.bookingId(),
                request.eventId(),
                request.userId(),
                request.amount(),
                result.declineReason(),
                Instant.now()
        );
        kafkaProducer.publish(
                KafkaTopics.PAYMENT_FAILED,
                request.bookingId().toString(),
                EventEnvelope.now(EventTypes.PAYMENT_FAILED, CorrelationId.currentOrNew(), event)
        );
    }
}
