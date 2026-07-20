package com.globalticketing.payment.dto;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.Money;
import com.globalticketing.common.domain.PaymentStatus;

public record PaymentResponse(
        UUID paymentId,
        UUID bookingId,
        UUID eventId,
        UUID userId,
        PaymentStatus status,
        Money amount,
        String providerReference,
        String failureReason,
        Instant requestedAt,
        Instant completedAt
) {
}
