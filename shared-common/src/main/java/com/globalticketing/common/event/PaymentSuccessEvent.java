package com.globalticketing.common.event;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.Money;
import com.globalticketing.common.validation.ValidationUtils;

public record PaymentSuccessEvent(
        UUID paymentId,
        UUID bookingId,
        UUID eventId,
        UUID userId,
        Money amount,
        Instant paidAt
) {

    public PaymentSuccessEvent {
        ValidationUtils.requireNonNull(paymentId, "paymentId");
        ValidationUtils.requireNonNull(bookingId, "bookingId");
        ValidationUtils.requireNonNull(eventId, "eventId");
        ValidationUtils.requireNonNull(userId, "userId");
        ValidationUtils.requireNonNull(amount, "amount");
        ValidationUtils.requireNonNull(paidAt, "paidAt");
    }
}
