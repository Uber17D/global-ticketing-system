package com.globalticketing.booking.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.globalticketing.common.domain.SeatStatus;
import com.globalticketing.common.validation.ValidationUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "seats",
        uniqueConstraints = {
                @UniqueConstraint(name = "seats_event_seat_number_unique", columnNames = {"event_id", "seat_number"}),
                @UniqueConstraint(name = "seats_event_seat_index_unique", columnNames = {"event_id", "seat_index"})
        }
)
public class BookingSeatEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private BookingEventEntity event;

    @Column(name = "seat_number", nullable = false, length = 64)
    private String seatNumber;

    @Column(name = "seat_index", nullable = false)
    private int seatIndex;

    @Column(name = "price_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal priceAmount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private SeatStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected BookingSeatEntity() {
    }

    private BookingSeatEntity(Builder builder) {
        this.id = builder.id;
        this.event = ValidationUtils.requireNonNull(builder.event, "event");
        this.seatNumber = ValidationUtils.requireSeatId(builder.seatNumber);
        this.seatIndex = Math.toIntExact(ValidationUtils.requireNonNegative(builder.seatIndex, "seatIndex"));
        this.priceAmount = ValidationUtils.requireNonNegative(builder.priceAmount, "priceAmount");
        this.currency = ValidationUtils.requireNonBlank(builder.currency, "currency").toUpperCase();
        this.status = ValidationUtils.requireNonNull(builder.status, "status");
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

    public BookingEventEntity getEvent() {
        return event;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public int getSeatIndex() {
        return seatIndex;
    }

    public BigDecimal getPriceAmount() {
        return priceAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private UUID id;
        private BookingEventEntity event;
        private String seatNumber;
        private int seatIndex;
        private BigDecimal priceAmount;
        private String currency;
        private SeatStatus status = SeatStatus.AVAILABLE;

        private Builder() {
        }

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder event(BookingEventEntity event) {
            this.event = event;
            return this;
        }

        public Builder seatNumber(String seatNumber) {
            this.seatNumber = seatNumber;
            return this;
        }

        public Builder seatIndex(int seatIndex) {
            this.seatIndex = seatIndex;
            return this;
        }

        public Builder priceAmount(BigDecimal priceAmount) {
            this.priceAmount = priceAmount;
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public Builder status(SeatStatus status) {
            this.status = status;
            return this;
        }

        public BookingSeatEntity build() {
            return new BookingSeatEntity(this);
        }
    }
}
