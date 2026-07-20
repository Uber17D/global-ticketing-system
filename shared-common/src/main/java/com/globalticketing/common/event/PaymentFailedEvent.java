package com.globalticketing.common.event;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.Money;
import com.globalticketing.common.validation.ValidationUtils;

public record PaymentFailedEvent(
        UUID paymentId,
        UUID bookingId,
        UUID eventId,
        UUID userId,
        Money amount,
        String reason,
        Instant failedAt
) {

    public PaymentFailedEvent {
        ValidationUtils.requireNonNull(paymentId, "paymentId");
        ValidationUtils.requireNonNull(bookingId, "bookingId");
        ValidationUtils.requireNonNull(eventId, "eventId");
        ValidationUtils.requireNonNull(userId, "userId");
        ValidationUtils.requireNonNull(amount, "amount");
        reason = ValidationUtils.requireNonBlank(reason, "reason");
        ValidationUtils.requireNonNull(failedAt, "failedAt");
    }
}
