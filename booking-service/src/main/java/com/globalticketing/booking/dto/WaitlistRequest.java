package com.globalticketing.booking.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record WaitlistRequest(
        @NotNull UUID eventId,
        @NotNull UUID userId,
        @Pattern(regexp = "^[A-Za-z0-9._-]{1,64}$") String requestedSeatId
) {
}
