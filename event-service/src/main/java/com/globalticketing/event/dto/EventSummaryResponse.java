package com.globalticketing.event.dto;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.Money;
import com.globalticketing.event.domain.EventStatus;

public record EventSummaryResponse(
        UUID id,
        String name,
        String venueName,
        String city,
        String country,
        String category,
        Instant startsAt,
        EventStatus status,
        int totalSeats,
        Money startingPrice
) {
}
