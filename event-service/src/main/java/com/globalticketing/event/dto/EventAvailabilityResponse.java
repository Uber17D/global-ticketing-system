package com.globalticketing.event.dto;

import java.util.List;
import java.util.UUID;

public record EventAvailabilityResponse(
        UUID eventId,
        int totalSeats,
        int availableSeats,
        int lockedSeats,
        int bookedSeats,
        List<SeatAvailabilityResponse> seats
) {

    public EventAvailabilityResponse {
        seats = List.copyOf(seats);
    }
}
