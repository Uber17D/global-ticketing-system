package com.globalticketing.payment.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import com.globalticketing.common.domain.PaymentStatus;
import com.globalticketing.payment.domain.PaymentEntity;
import com.globalticketing.payment.dto.PaymentRequest;
import com.globalticketing.payment.infrastructure.kafka.PaymentKafkaProducer;
import com.globalticketing.payment.mapper.PaymentMapper;
import com.globalticketing.payment.metrics.PaymentMetrics;
import com.globalticketing.payment.repository.PaymentRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

class PaymentApplicationServiceTest {

    @Test
    void simulateSuccessfulPaymentPersistsAndPublishesEvent() {
        PaymentRepository repository = mock(PaymentRepository.class);
        when(repository.findByBookingId(any())).thenReturn(Optional.empty());
        when(repository.save(any(PaymentEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        PaymentKafkaProducer producer = mock(PaymentKafkaProducer.class);
        PaymentApplicationService service = new PaymentApplicationService(
                repository,
                command -> PaymentSimulationResult.approved("SIM-APPROVED"),
                producer,
                new PaymentMapper(),
                new PaymentMetrics(new SimpleMeterRegistry())
        );
        PaymentRequest request = new PaymentRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("1800.00"),
                "INR",
                false
        );

        var response = service.simulate(request);

        assertThat(response.status()).isEqualTo(PaymentStatus.SUCCEEDED);
        assertThat(response.providerReference()).isEqualTo("SIM-APPROVED");
        verify(repository).save(any(PaymentEntity.class));
        verify(producer).publish(org.mockito.ArgumentMatchers.eq("payment-success"), any(), any());
    }

    @Test
    void existingPaymentForBookingIsIdempotent() {
        PaymentRepository repository = mock(PaymentRepository.class);
        PaymentEntity existing = PaymentEntity.builder()
                .id(UUID.randomUUID())
                .bookingId(UUID.randomUUID())
                .eventId(UUID.randomUUID())
                .userId(UUID.randomUUID())
                .money(com.globalticketing.common.domain.Money.of(new BigDecimal("1800.00"), "INR"))
                .providerReference("SIM-EXISTING")
                .requestedAt(java.time.Instant.now())
                .build();
        existing.succeed(java.time.Instant.now());
        when(repository.findByBookingId(any())).thenReturn(Optional.of(existing));
        PaymentKafkaProducer producer = mock(PaymentKafkaProducer.class);
        PaymentApplicationService service = new PaymentApplicationService(
                repository,
                command -> PaymentSimulationResult.approved("SIM-NEW"),
                producer,
                new PaymentMapper(),
                new PaymentMetrics(new SimpleMeterRegistry())
        );

        var response = service.simulate(new PaymentRequest(
                existing.getBookingId(),
                existing.getEventId(),
                existing.getUserId(),
                new BigDecimal("1800.00"),
                "INR",
                false
        ));

        assertThat(response.paymentId()).isEqualTo(existing.getId());
        verify(repository, times(0)).save(any(PaymentEntity.class));
        verify(producer, times(0)).publish(any(), any(), any());
    }
}
