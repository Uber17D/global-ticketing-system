package com.globalticketing.event.domain;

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

@Entity
@Table(name = "seats")
public class SeatEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private EventEntity event;

    @Column(name = "seat_number", nullable = false, length = 64)
    private String seatNumber;

    @Column(name = "seat_index", nullable = false)
    private int seatIndex;

    @Column(name = "section_name", nullable = false, length = 100)
    private String sectionName;

    @Column(name = "row_label", nullable = false, length = 50)
    private String rowLabel;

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

    protected SeatEntity() {
    }

    private SeatEntity(Builder builder) {
        this.id = builder.id;
        this.event = ValidationUtils.requireNonNull(builder.event, "event");
        this.seatNumber = ValidationUtils.requireSeatId(builder.seatNumber);
        this.seatIndex = Math.toIntExact(ValidationUtils.requireNonNegative(builder.seatIndex, "seatIndex"));
        this.sectionName = ValidationUtils.requireNonBlank(builder.sectionName, "sectionName");
        this.rowLabel = ValidationUtils.requireNonBlank(builder.rowLabel, "rowLabel");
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

    public void markBooked() {
        this.status = SeatStatus.BOOKED;
    }

    public void markAvailable() {
        this.status = SeatStatus.AVAILABLE;
    }

    public UUID getId() {
        return id;
    }

    public EventEntity getEvent() {
        return event;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public int getSeatIndex() {
        return seatIndex;
    }

    public String getSectionName() {
        return sectionName;
    }

    public String getRowLabel() {
        return rowLabel;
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
        private EventEntity event;
        private String seatNumber;
        private int seatIndex;
        private String sectionName;
        private String rowLabel;
        private BigDecimal priceAmount;
        private String currency;
        private SeatStatus status = SeatStatus.AVAILABLE;

        private Builder() {
        }

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder event(EventEntity event) {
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

        public Builder sectionName(String sectionName) {
            this.sectionName = sectionName;
            return this;
        }

        public Builder rowLabel(String rowLabel) {
            this.rowLabel = rowLabel;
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

        public SeatEntity build() {
            return new SeatEntity(this);
        }
    }
}
