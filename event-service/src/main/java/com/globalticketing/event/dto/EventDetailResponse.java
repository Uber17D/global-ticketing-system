package com.globalticketing.event.dto;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.Money;
import com.globalticketing.event.domain.EventStatus;

public record EventDetailResponse(
        UUID id,
        String name,
        String description,
        String venueName,
        String city,
        String country,
        String category,
        String timezone,
        Instant startsAt,
        Instant endsAt,
        EventStatus status,
        int totalSeats,
        Money startingPrice
) {
}
