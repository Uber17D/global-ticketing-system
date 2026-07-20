package com.globalticketing.payment.repository;

import java.util.Optional;
import java.util.UUID;

import com.globalticketing.payment.domain.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentEntity, UUID> {

    Optional<PaymentEntity> findByBookingId(UUID bookingId);
}
