CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE events (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE seats (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    seat_number VARCHAR(64) NOT NULL,
    seat_index INTEGER NOT NULL CHECK (seat_index >= 0),
    price_amount NUMERIC(12, 2) NOT NULL CHECK (price_amount >= 0),
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT seats_event_seat_number_unique UNIQUE (event_id, seat_number),
    CONSTRAINT seats_event_seat_index_unique UNIQUE (event_id, seat_index)
);

CREATE TABLE bookings (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    seat_id VARCHAR(64) NOT NULL,
    user_id UUID NOT NULL,
    payment_id UUID,
    status VARCHAR(32) NOT NULL,
    amount NUMERIC(12, 2) NOT NULL CHECK (amount >= 0),
    currency VARCHAR(3) NOT NULL,
    requested_at TIMESTAMPTZ NOT NULL,
    confirmed_at TIMESTAMPTZ,
    cancelled_at TIMESTAMPTZ,
    expires_at TIMESTAMPTZ NOT NULL,
    failure_reason VARCHAR(500),
    cancellation_reason VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT bookings_event_fk FOREIGN KEY (event_id) REFERENCES events(id),
    CONSTRAINT bookings_seat_fk FOREIGN KEY (event_id, seat_id) REFERENCES seats(event_id, seat_number)
);

CREATE UNIQUE INDEX idx_bookings_confirmed_seat ON bookings (event_id, seat_id)
WHERE status = 'CONFIRMED';

CREATE INDEX idx_bookings_user_status ON bookings (user_id, status);
CREATE INDEX idx_bookings_event_status ON bookings (event_id, status);
CREATE INDEX idx_bookings_payment_id ON bookings (payment_id);

CREATE TABLE waitlist (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    requested_seat_id VARCHAR(64),
    user_id UUID NOT NULL,
    status VARCHAR(32) NOT NULL,
    position_number BIGINT NOT NULL CHECK (position_number > 0),
    requested_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT waitlist_requested_seat_fk FOREIGN KEY (event_id, requested_seat_id)
        REFERENCES seats(event_id, seat_number)
);

CREATE INDEX idx_waitlist_event_status_position ON waitlist (event_id, status, position_number);
CREATE INDEX idx_waitlist_user_status ON waitlist (user_id, status);
