package com.globalticketing.payment.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.Money;
import com.globalticketing.common.domain.PaymentStatus;
import com.globalticketing.payment.domain.PaymentEntity;
import org.junit.jupiter.api.Test;

class PaymentMapperTest {

    private final PaymentMapper mapper = new PaymentMapper();

    @Test
    void mapsPaymentEntityToResponse() {
        UUID paymentId = UUID.randomUUID();
        UUID bookingId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant requestedAt = Instant.parse("2026-06-30T09:00:00Z");
        PaymentEntity payment = PaymentEntity.builder()
                .id(paymentId)
                .bookingId(bookingId)
                .eventId(eventId)
                .userId(userId)
                .status(PaymentStatus.PENDING)
                .money(Money.of(new BigDecimal("2500.00"), "INR"))
                .providerReference("SIM-123")
                .requestedAt(requestedAt)
                .build();
        payment.succeed(requestedAt.plusSeconds(2));

        var response = mapper.toResponse(payment);

        assertThat(response.paymentId()).isEqualTo(paymentId);
        assertThat(response.bookingId()).isEqualTo(bookingId);
        assertThat(response.eventId()).isEqualTo(eventId);
        assertThat(response.userId()).isEqualTo(userId);
        assertThat(response.status()).isEqualTo(PaymentStatus.SUCCEEDED);
        assertThat(response.amount().amount()).isEqualByComparingTo("2500.00");
        assertThat(response.providerReference()).isEqualTo("SIM-123");
    }
}
