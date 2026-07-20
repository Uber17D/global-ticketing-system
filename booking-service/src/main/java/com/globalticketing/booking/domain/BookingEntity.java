package com.globalticketing.booking.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.BookingStatus;
import com.globalticketing.common.domain.Money;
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
@Table(name = "bookings")
public class BookingEntity implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "seat_id", nullable = false, length = 64)
    private String seatId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "payment_id")
    private UUID paymentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private BookingStatus status;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Transient
    private boolean newEntity = true;

    protected BookingEntity() {
    }

    private BookingEntity(Builder builder) {
        this.id = ValidationUtils.requireNonNull(builder.id, "id");
        this.eventId = ValidationUtils.requireNonNull(builder.eventId, "eventId");
        this.seatId = ValidationUtils.requireSeatId(builder.seatId);
        this.userId = ValidationUtils.requireNonNull(builder.userId, "userId");
        this.paymentId = builder.paymentId;
        this.status = ValidationUtils.requireNonNull(builder.status, "status");
        Money money = ValidationUtils.requireNonNull(builder.money, "money");
        this.amount = money.amount();
        this.currency = money.currency();
        this.requestedAt = ValidationUtils.requireNonNull(builder.requestedAt, "requestedAt");
        this.expiresAt = ValidationUtils.requireNonNull(builder.expiresAt, "expiresAt");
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

    public void confirm(UUID paymentId, Instant confirmedAt) {
        if (status == BookingStatus.CANCELLED || status == BookingStatus.FAILED || status == BookingStatus.EXPIRED) {
            throw new IllegalStateException("Cannot confirm booking in status " + status);
        }
        this.paymentId = ValidationUtils.requireNonNull(paymentId, "paymentId");
        this.status = BookingStatus.CONFIRMED;
        this.confirmedAt = ValidationUtils.requireNonNull(confirmedAt, "confirmedAt");
        this.failureReason = null;
    }

    public void cancel(String reason, Instant cancelledAt) {
        if (status == BookingStatus.CANCELLED) {
            return;
        }
        this.status = BookingStatus.CANCELLED;
        this.cancellationReason = ValidationUtils.requireNonBlank(reason, "reason");
        this.cancelledAt = ValidationUtils.requireNonNull(cancelledAt, "cancelledAt");
    }

    public void fail(String reason) {
        this.status = BookingStatus.FAILED;
        this.failureReason = ValidationUtils.requireNonBlank(reason, "reason");
    }

    public UUID getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return newEntity;
    }

    public UUID getEventId() {
        return eventId;
    }

    public String getSeatId() {
        return seatId;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getPaymentId() {
        return paymentId;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public Money getMoney() {
        return Money.of(amount, currency);
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public Instant getConfirmedAt() {
        return confirmedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private UUID id;
        private UUID eventId;
        private String seatId;
        private UUID userId;
        private UUID paymentId;
        private BookingStatus status = BookingStatus.REQUESTED;
        private Money money;
        private Instant requestedAt;
        private Instant expiresAt;

        private Builder() {
        }

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder eventId(UUID eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder seatId(String seatId) {
            this.seatId = seatId;
            return this;
        }

        public Builder userId(UUID userId) {
            this.userId = userId;
            return this;
        }

        public Builder paymentId(UUID paymentId) {
            this.paymentId = paymentId;
            return this;
        }

        public Builder status(BookingStatus status) {
            this.status = status;
            return this;
        }

        public Builder money(Money money) {
            this.money = money;
            return this;
        }

        public Builder requestedAt(Instant requestedAt) {
            this.requestedAt = requestedAt;
            return this;
        }

        public Builder expiresAt(Instant expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        public BookingEntity build() {
            return new BookingEntity(this);
        }
    }
}
