package com.globalticketing.event.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.globalticketing.common.validation.ValidationUtils;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "events")
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Column(name = "venue_name", nullable = false, length = 200)
    private String venueName;

    @Column(nullable = false, length = 120)
    private String city;

    @Column(nullable = false, length = 2)
    private String country;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false, length = 80)
    private String timezone;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private EventStatus status;

    @Column(name = "total_seats", nullable = false)
    private int totalSeats;

    @Column(name = "base_price_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal basePriceAmount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SeatEntity> seats = new ArrayList<>();

    protected EventEntity() {
    }

    private EventEntity(Builder builder) {
        this.id = builder.id;
        this.name = ValidationUtils.requireNonBlank(builder.name, "name");
        this.description = ValidationUtils.requireNonBlank(builder.description, "description");
        this.venueName = ValidationUtils.requireNonBlank(builder.venueName, "venueName");
        this.city = ValidationUtils.requireNonBlank(builder.city, "city");
        this.country = ValidationUtils.requireNonBlank(builder.country, "country").toUpperCase();
        this.category = ValidationUtils.requireNonBlank(builder.category, "category");
        this.timezone = ValidationUtils.requireNonBlank(builder.timezone, "timezone");
        this.startsAt = ValidationUtils.requireNonNull(builder.startsAt, "startsAt");
        this.endsAt = ValidationUtils.requireNonNull(builder.endsAt, "endsAt");
        this.status = ValidationUtils.requireNonNull(builder.status, "status");
        this.totalSeats = Math.toIntExact(ValidationUtils.requireNonNegative(builder.totalSeats, "totalSeats"));
        this.basePriceAmount = ValidationUtils.requireNonNegative(builder.basePriceAmount, "basePriceAmount");
        this.currency = ValidationUtils.requireNonBlank(builder.currency, "currency").toUpperCase();
        validateSchedule();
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

    public void changeStatus(EventStatus status) {
        this.status = ValidationUtils.requireNonNull(status, "status");
    }

    private void validateSchedule() {
        if (!endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("endsAt must be after startsAt");
        }
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getVenueName() {
        return venueName;
    }

    public String getCity() {
        return city;
    }

    public String getCountry() {
        return country;
    }

    public String getCategory() {
        return category;
    }

    public String getTimezone() {
        return timezone;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public EventStatus getStatus() {
        return status;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public BigDecimal getBasePriceAmount() {
        return basePriceAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private UUID id;
        private String name;
        private String description;
        private String venueName;
        private String city;
        private String country;
        private String category;
        private String timezone;
        private Instant startsAt;
        private Instant endsAt;
        private EventStatus status = EventStatus.SCHEDULED;
        private int totalSeats;
        private BigDecimal basePriceAmount;
        private String currency;

        private Builder() {
        }

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder venueName(String venueName) {
            this.venueName = venueName;
            return this;
        }

        public Builder city(String city) {
            this.city = city;
            return this;
        }

        public Builder country(String country) {
            this.country = country;
            return this;
        }

        public Builder category(String category) {
            this.category = category;
            return this;
        }

        public Builder timezone(String timezone) {
            this.timezone = timezone;
            return this;
        }

        public Builder startsAt(Instant startsAt) {
            this.startsAt = startsAt;
            return this;
        }

        public Builder endsAt(Instant endsAt) {
            this.endsAt = endsAt;
            return this;
        }

        public Builder status(EventStatus status) {
            this.status = status;
            return this;
        }

        public Builder totalSeats(int totalSeats) {
            this.totalSeats = totalSeats;
            return this;
        }

        public Builder basePriceAmount(BigDecimal basePriceAmount) {
            this.basePriceAmount = basePriceAmount;
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public EventEntity build() {
            return new EventEntity(this);
        }
    }
}
