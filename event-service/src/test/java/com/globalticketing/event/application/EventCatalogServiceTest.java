package com.globalticketing.event.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.globalticketing.event.domain.EventEntity;
import com.globalticketing.event.domain.EventStatus;
import com.globalticketing.event.domain.SeatEntity;
import com.globalticketing.event.dto.EventAvailabilityResponse;
import com.globalticketing.event.mapper.EventMapper;
import com.globalticketing.event.metrics.EventMetrics;
import com.globalticketing.event.repository.EventRepository;
import com.globalticketing.event.repository.SeatRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

class EventCatalogServiceTest {

    private final EventRepository eventRepository = mock(EventRepository.class);
    private final SeatRepository seatRepository = mock(SeatRepository.class);
    private final SeatAvailabilityReader seatAvailabilityReader = mock(SeatAvailabilityReader.class);
    private final EventCatalogService service = new EventCatalogService(
            eventRepository,
            seatRepository,
            seatAvailabilityReader,
            new EventMapper(),
            new EventMetrics(new SimpleMeterRegistry())
    );

    @Test
    void returnsAvailabilityFromRedisRuntimeState() {
        UUID eventId = UUID.randomUUID();
        EventEntity event = event(eventId);
        SeatEntity seatOne = seat(event, "A-1", 0);
        SeatEntity seatTwo = seat(event, "A-2", 1);
        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));
        when(seatRepository.findByEventIdOrderBySeatIndexAsc(eventId)).thenReturn(List.of(seatOne, seatTwo));
        when(seatAvailabilityReader.read(eventId, List.of(seatOne, seatTwo))).thenReturn(Map.of(
                "A-1", new SeatRuntimeAvailability(true, false),
                "A-2", new SeatRuntimeAvailability(false, true)
        ));

        EventAvailabilityResponse response = service.getAvailability(eventId);

        assertThat(response.totalSeats()).isEqualTo(2);
        assertThat(response.bookedSeats()).isEqualTo(1);
        assertThat(response.lockedSeats()).isEqualTo(1);
        assertThat(response.availableSeats()).isZero();
    }

    private static EventEntity event(UUID eventId) {
        return EventEntity.builder()
                .id(eventId)
                .name("Concert")
                .description("Live music event")
                .venueName("Arena")
                .city("Mumbai")
                .country("IN")
                .category("Music")
                .timezone("Asia/Kolkata")
                .startsAt(Instant.parse("2026-10-15T14:00:00Z"))
                .endsAt(Instant.parse("2026-10-15T18:00:00Z"))
                .status(EventStatus.SCHEDULED)
                .totalSeats(2)
                .basePriceAmount(new BigDecimal("1000.00"))
                .currency("INR")
                .build();
    }

    private static SeatEntity seat(EventEntity event, String seatNumber, int seatIndex) {
        return SeatEntity.builder()
                .event(event)
                .seatNumber(seatNumber)
                .seatIndex(seatIndex)
                .sectionName("Premium")
                .rowLabel("A")
                .priceAmount(new BigDecimal("1000.00"))
                .currency("INR")
                .build();
    }
}
