package com.globalticketing.payment.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import com.globalticketing.common.EventEnvelope;
import com.globalticketing.common.domain.Money;
import com.globalticketing.common.domain.PaymentStatus;
import com.globalticketing.common.event.EventTypes;
import com.globalticketing.common.event.PaymentSuccessEvent;
import com.globalticketing.payment.domain.PaymentEntity;
import com.globalticketing.payment.metrics.PaymentMetrics;
import com.globalticketing.payment.repository.PaymentRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

class PaymentLedgerServiceTest {

    @Test
    void recordsPaymentSuccessEventIntoLedger() {
        PaymentRepository repository = mock(PaymentRepository.class);
        when(repository.findById(any())).thenReturn(Optional.empty());
        when(repository.save(any(PaymentEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        PaymentLedgerService service = new PaymentLedgerService(
                repository,
                new PaymentMetrics(new SimpleMeterRegistry())
        );
        UUID paymentId = UUID.randomUUID();
        PaymentSuccessEvent event = new PaymentSuccessEvent(
                paymentId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                Money.of(new BigDecimal("5000.00"), "INR"),
                Instant.now()
        );
        EventEnvelope<PaymentSuccessEvent> envelope = EventEnvelope.now(
                EventTypes.PAYMENT_SUCCESS,
                "payment-test-correlation",
                event
        );

        PaymentEntity saved = service.recordSuccess(envelope);

        assertThat(saved.getId()).isEqualTo(paymentId);
        assertThat(saved.getStatus()).isEqualTo(PaymentStatus.SUCCEEDED);
        assertThat(saved.getMoney().amount()).isEqualByComparingTo("5000.00");
    }
}
