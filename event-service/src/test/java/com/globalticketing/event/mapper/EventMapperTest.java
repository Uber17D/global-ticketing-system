package com.globalticketing.event.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.globalticketing.common.domain.SeatStatus;
import com.globalticketing.event.application.SeatRuntimeAvailability;
import com.globalticketing.event.domain.EventEntity;
import com.globalticketing.event.domain.EventStatus;
import com.globalticketing.event.domain.SeatEntity;
import com.globalticketing.event.dto.EventAvailabilityResponse;
import org.junit.jupiter.api.Test;

class EventMapperTest {

    private final EventMapper mapper = new EventMapper();

    @Test
    void mapsRuntimeSeatAvailability() {
        EventEntity event = event();
        SeatEntity availableSeat = seat(event, "A-1", 0);
        SeatEntity lockedSeat = seat(event, "A-2", 1);
        SeatEntity bookedSeat = seat(event, "A-3", 2);

        EventAvailabilityResponse response = mapper.toAvailability(
                event,
                List.of(availableSeat, lockedSeat, bookedSeat),
                Map.of(
                        "A-2", new SeatRuntimeAvailability(false, true),
                        "A-3", new SeatRuntimeAvailability(true, false)
                )
        );

        assertThat(response.availableSeats()).isEqualTo(1);
        assertThat(response.lockedSeats()).isEqualTo(1);
        assertThat(response.bookedSeats()).isEqualTo(1);
        assertThat(response.seats()).extracting("status")
                .containsExactly(SeatStatus.AVAILABLE, SeatStatus.LOCKED, SeatStatus.BOOKED);
    }

    private static EventEntity event() {
        return EventEntity.builder()
                .id(UUID.randomUUID())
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
                .totalSeats(3)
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
