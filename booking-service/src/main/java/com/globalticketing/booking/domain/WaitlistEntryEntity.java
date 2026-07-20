package com.globalticketing.booking.domain;

import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.validation.ValidationUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "waitlist")
public class WaitlistEntryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "requested_seat_id", length = 64)
    private String requestedSeatId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private WaitlistStatus status;

    @Column(name = "position_number", nullable = false)
    private long position;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected WaitlistEntryEntity() {
    }

    private WaitlistEntryEntity(Builder builder) {
        this.eventId = ValidationUtils.requireNonNull(builder.eventId, "eventId");
        this.requestedSeatId = builder.requestedSeatId == null ? null : ValidationUtils.requireSeatId(builder.requestedSeatId);
        this.userId = ValidationUtils.requireNonNull(builder.userId, "userId");
        this.status = ValidationUtils.requireNonNull(builder.status, "status");
        this.position = ValidationUtils.requireNonNegative(builder.position, "position");
        this.requestedAt = ValidationUtils.requireNonNull(builder.requestedAt, "requestedAt");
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

    public UUID getId() {
        return id;
    }

    public UUID getEventId() {
        return eventId;
    }

    public String getRequestedSeatId() {
        return requestedSeatId;
    }

    public UUID getUserId() {
        return userId;
    }

    public WaitlistStatus getStatus() {
        return status;
    }

    public long getPosition() {
        return position;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private UUID eventId;
        private String requestedSeatId;
        private UUID userId;
        private WaitlistStatus status = WaitlistStatus.WAITING;
        private long position;
        private Instant requestedAt;

        private Builder() {
        }

        public Builder eventId(UUID eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder requestedSeatId(String requestedSeatId) {
            this.requestedSeatId = requestedSeatId;
            return this;
        }

        public Builder userId(UUID userId) {
            this.userId = userId;
            return this;
        }

        public Builder status(WaitlistStatus status) {
            this.status = status;
            return this;
        }

        public Builder position(long position) {
            this.position = position;
            return this;
        }

        public Builder requestedAt(Instant requestedAt) {
            this.requestedAt = requestedAt;
            return this;
        }

        public WaitlistEntryEntity build() {
            return new WaitlistEntryEntity(this);
        }
    }
}
