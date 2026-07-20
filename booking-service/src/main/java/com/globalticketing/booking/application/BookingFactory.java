package com.globalticketing.booking.application;

import java.time.Instant;

import com.globalticketing.booking.domain.BookingEntity;
import com.globalticketing.common.domain.BookingStatus;
import com.globalticketing.common.domain.Money;
import com.globalticketing.common.event.BookingRequestedEvent;
import com.globalticketing.common.redis.RedisPolicy;
import org.springframework.stereotype.Component;

@Component
public class BookingFactory {

    public BookingEntity requested(BookingRequestedEvent event) {
        Money amount = event.amount();
        Instant expiresAt = event.requestedAt().plus(RedisPolicy.SEAT_LOCK_TTL);
        return BookingEntity.builder()
                .id(event.bookingId())
                .eventId(event.eventId())
                .seatId(event.seatId())
                .userId(event.userId())
                .paymentId(event.paymentId())
                .status(BookingStatus.REQUESTED)
                .money(amount)
                .requestedAt(event.requestedAt())
                .expiresAt(expiresAt)
                .build();
    }
}
