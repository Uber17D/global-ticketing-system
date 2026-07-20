package com.globalticketing.booking.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import com.globalticketing.booking.domain.BookingEventEntity;
import com.globalticketing.booking.domain.BookingSeatEntity;
import com.globalticketing.booking.dto.BookSeatRequest;
import com.globalticketing.booking.infrastructure.kafka.BookingKafkaProducer;
import com.globalticketing.booking.mapper.BookingMapper;
import com.globalticketing.booking.metrics.BookingMetrics;
import com.globalticketing.booking.repository.BookingRepository;
import com.globalticketing.booking.repository.BookingSeatRepository;
import com.globalticketing.common.domain.SeatStatus;
import com.globalticketing.common.error.SeatUnavailableException;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

class BookingCommandServiceTest {

    @Test
    void concurrentBookingRequestsAllowExactlyOneWinner() throws Exception {
        UUID eventId = UUID.randomUUID();
        BookingSeatEntity seat = seat(eventId, "A-1", 0);
        BookingSeatRepository seatRepository = mock(BookingSeatRepository.class);
        when(seatRepository.findByEventIdAndSeatNumber(eventId, "A-1")).thenReturn(Optional.of(seat));

        BookingKafkaProducer kafkaProducer = mock(BookingKafkaProducer.class);
        BookingCommandService service = new BookingCommandService(
                seatRepository,
                mock(BookingRepository.class),
                new SingleWinnerSeatLockService(),
                request -> PaymentSimulationResult.approved(UUID.randomUUID()),
                kafkaProducer,
                new BookingMapper(),
                new BookingMetrics(new SimpleMeterRegistry())
        );

        int users = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(32);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>(users);
        for (int index = 0; index < users; index++) {
            futures.add(executor.submit(bookSeatTask(service, eventId, start)));
        }

        start.countDown();

        int success = 0;
        int failed = 0;
        for (Future<Boolean> future : futures) {
            if (future.get()) {
                success++;
            } else {
                failed++;
            }
        }
        executor.shutdownNow();

        assertThat(success).isOne();
        assertThat(failed).isEqualTo(999);
        verify(kafkaProducer, times(2)).publish(any(), any(), any());
    }

    private Callable<Boolean> bookSeatTask(BookingCommandService service, UUID eventId, CountDownLatch start) {
        return () -> {
            start.await();
            try {
                service.book(new BookSeatRequest(eventId, "A-1", UUID.randomUUID(), null, false));
                return true;
            } catch (SeatUnavailableException exception) {
                return false;
            }
        };
    }

    private BookingSeatEntity seat(UUID eventId, String seatNumber, int seatIndex) {
        BookingEventEntity event = BookingEventEntity.builder()
                .id(eventId)
                .name("Global Rock Night")
                .status("SCHEDULED")
                .build();
        return BookingSeatEntity.builder()
                .event(event)
                .seatNumber(seatNumber)
                .seatIndex(seatIndex)
                .priceAmount(new BigDecimal("5000.00"))
                .currency("INR")
                .status(SeatStatus.AVAILABLE)
                .build();
    }

    private static final class SingleWinnerSeatLockService implements SeatLockService {
        private final AtomicBoolean winnerChosen = new AtomicBoolean();

        @Override
        public SeatLockResult lockSeat(BookingSeatEntity seat, UUID userId) {
            return new SeatLockResult(SeatLockOutcome.LOCKED, UUID.randomUUID().toString(), Instant.now().plusSeconds(300));
        }

        @Override
        public SeatLockResult reserveForBooking(BookingSeatEntity seat, UUID bookingId, String existingLockToken) {
            if (winnerChosen.compareAndSet(false, true)) {
                return new SeatLockResult(SeatLockOutcome.LOCKED, bookingId.toString(), Instant.now().plusSeconds(300));
            }
            return new SeatLockResult(SeatLockOutcome.ALREADY_LOCKED, null, Instant.now().plusSeconds(300));
        }

        @Override
        public boolean confirmBooking(BookingSeatEntity seat, UUID bookingId) {
            return true;
        }

        @Override
        public void releaseBooking(BookingSeatEntity seat, UUID bookingId) {
        }
    }
}
