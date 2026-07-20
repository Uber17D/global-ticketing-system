package com.globalticketing.event.dto;

import com.globalticketing.common.domain.Money;
import com.globalticketing.common.domain.SeatStatus;

public record SeatAvailabilityResponse(
        String seatNumber,
        int seatIndex,
        String sectionName,
        String rowLabel,
        SeatStatus status,
        Money price
) {
}
