ALTER TABLE reservations
    ADD COLUMN user_id      UUID          NOT NULL REFERENCES users (id),
    ADD COLUMN event_id     UUID          NOT NULL REFERENCES events (id),
    ADD COLUMN status       VARCHAR(30)   NOT NULL,
    ADD COLUMN total_amount NUMERIC(12,2) NOT NULL,
    ADD COLUMN currency     CHAR(3)       NOT NULL,
    ADD COLUMN expires_at   TIMESTAMPTZ   NOT NULL,
    ADD COLUMN confirmed_at TIMESTAMPTZ,
    ADD COLUMN created_at   TIMESTAMPTZ   NOT NULL,
    ADD COLUMN updated_at   TIMESTAMPTZ   NOT NULL;

CREATE TABLE reservation_items
(
    id             UUID PRIMARY KEY,
    reservation_id UUID          NOT NULL REFERENCES reservations (id),
    event_seat_id  UUID          NOT NULL REFERENCES event_seats (id),
    unit_price     NUMERIC(12,2) NOT NULL
);
