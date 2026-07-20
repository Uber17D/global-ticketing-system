package com.globalticketing.booking.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record BookSeatRequest(
        @NotNull UUID eventId,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9._-]{1,64}$") String seatId,
        @NotNull UUID userId,
        String lockToken,
        boolean simulatePaymentFailure
) {
}
