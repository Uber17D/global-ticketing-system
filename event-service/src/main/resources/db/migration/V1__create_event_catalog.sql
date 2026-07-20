CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    venue_name VARCHAR(200) NOT NULL,
    city VARCHAR(120) NOT NULL,
    country VARCHAR(2) NOT NULL,
    category VARCHAR(80) NOT NULL,
    timezone VARCHAR(80) NOT NULL,
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(32) NOT NULL,
    total_seats INTEGER NOT NULL CHECK (total_seats >= 0),
    base_price_amount NUMERIC(12, 2) NOT NULL CHECK (base_price_amount >= 0),
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT events_time_check CHECK (ends_at > starts_at)
);

CREATE TABLE seats (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    seat_number VARCHAR(64) NOT NULL,
    seat_index INTEGER NOT NULL CHECK (seat_index >= 0),
    section_name VARCHAR(100) NOT NULL,
    row_label VARCHAR(50) NOT NULL,
    price_amount NUMERIC(12, 2) NOT NULL CHECK (price_amount >= 0),
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT seats_event_seat_number_unique UNIQUE (event_id, seat_number),
    CONSTRAINT seats_event_seat_index_unique UNIQUE (event_id, seat_index)
);

CREATE INDEX idx_events_status_starts_at ON events (status, starts_at);
CREATE INDEX idx_events_city_category ON events (city, category);
CREATE INDEX idx_seats_event_id ON seats (event_id);
CREATE INDEX idx_seats_event_status ON seats (event_id, status);
