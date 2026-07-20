package com.globalticketing.payment.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.Money;
import com.globalticketing.common.domain.PaymentStatus;
import com.globalticketing.common.validation.ValidationUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "payments")
public class PaymentEntity implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column(name = "booking_id", nullable = false)
    private UUID bookingId;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PaymentStatus status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "provider_reference", nullable = false, length = 120)
    private String providerReference;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Transient
    private boolean newEntity = true;

    protected PaymentEntity() {
    }

    private PaymentEntity(Builder builder) {
        this.id = ValidationUtils.requireNonNull(builder.id, "id");
        this.bookingId = ValidationUtils.requireNonNull(builder.bookingId, "bookingId");
        this.eventId = ValidationUtils.requireNonNull(builder.eventId, "eventId");
        this.userId = ValidationUtils.requireNonNull(builder.userId, "userId");
        this.status = ValidationUtils.requireNonNull(builder.status, "status");
        Money money = ValidationUtils.requireNonNull(builder.money, "money");
        this.amount = money.amount();
        this.currency = money.currency();
        this.providerReference = ValidationUtils.requireNonBlank(builder.providerReference, "providerReference");
        this.failureReason = builder.failureReason;
        this.requestedAt = ValidationUtils.requireNonNull(builder.requestedAt, "requestedAt");
        this.completedAt = builder.completedAt;
    }

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = Instant.now();
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        this.newEntity = false;
    }

    public void succeed(Instant completedAt) {
        this.status = PaymentStatus.SUCCEEDED;
        this.failureReason = null;
        this.completedAt = ValidationUtils.requireNonNull(completedAt, "completedAt");
    }

    public void fail(String reason, Instant completedAt) {
        this.status = PaymentStatus.FAILED;
        this.failureReason = ValidationUtils.requireNonBlank(reason, "reason");
        this.completedAt = ValidationUtils.requireNonNull(completedAt, "completedAt");
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return newEntity;
    }

    public UUID getBookingId() {
        return bookingId;
    }

    public UUID getEventId() {
        return eventId;
    }

    public UUID getUserId() {
        return userId;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public Money getMoney() {
        return Money.of(amount, currency);
    }

    public String getProviderReference() {
        return providerReference;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private UUID id;
        private UUID bookingId;
        private UUID eventId;
        private UUID userId;
        private PaymentStatus status = PaymentStatus.PENDING;
        private Money money;
        private String providerReference;
        private String failureReason;
        private Instant requestedAt;
        private Instant completedAt;

        private Builder() {
        }

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder bookingId(UUID bookingId) {
            this.bookingId = bookingId;
            return this;
        }

        public Builder eventId(UUID eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder userId(UUID userId) {
            this.userId = userId;
            return this;
        }

        public Builder status(PaymentStatus status) {
            this.status = status;
            return this;
        }

        public Builder money(Money money) {
            this.money = money;
            return this;
        }

        public Builder providerReference(String providerReference) {
            this.providerReference = providerReference;
            return this;
        }

        public Builder failureReason(String failureReason) {
            this.failureReason = failureReason;
            return this;
        }

        public Builder requestedAt(Instant requestedAt) {
            this.requestedAt = requestedAt;
            return this;
        }

        public Builder completedAt(Instant completedAt) {
            this.completedAt = completedAt;
            return this;
        }

        public PaymentEntity build() {
            return new PaymentEntity(this);
        }
    }
}
