package com.globalticketing.booking.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.booking.domain.BookingEntity;
import com.globalticketing.common.domain.BookingStatus;
import com.globalticketing.common.domain.Money;
import org.junit.jupiter.api.Test;

class BookingMapperTest {

    private final BookingMapper mapper = new BookingMapper();

    @Test
    void mapsBookingEntityToResponse() {
        UUID bookingId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID paymentId = UUID.randomUUID();
        Instant requestedAt = Instant.parse("2026-06-29T09:00:00Z");
        BookingEntity booking = BookingEntity.builder()
                .id(bookingId)
                .eventId(eventId)
                .seatId("A-1")
                .userId(userId)
                .paymentId(paymentId)
                .status(BookingStatus.REQUESTED)
                .money(Money.of(new java.math.BigDecimal("5000.00"), "INR"))
                .requestedAt(requestedAt)
                .expiresAt(requestedAt.plusSeconds(300))
                .build();
        booking.confirm(paymentId, requestedAt.plusSeconds(3));

        var response = mapper.toBookingResponse(booking);

        assertThat(response.bookingId()).isEqualTo(bookingId);
        assertThat(response.eventId()).isEqualTo(eventId);
        assertThat(response.seatId()).isEqualTo("A-1");
        assertThat(response.userId()).isEqualTo(userId);
        assertThat(response.paymentId()).isEqualTo(paymentId);
        assertThat(response.status()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(response.amount().amount()).isEqualByComparingTo("5000.00");
    }
}
