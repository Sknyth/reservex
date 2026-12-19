-- Booking fields can be added in a later migration.
CREATE TABLE reservations
(
    id UUID PRIMARY KEY
);

CREATE TABLE event_seats
(
    id             UUID PRIMARY KEY,
    event_id       UUID          NOT NULL REFERENCES events (id),
    venue_seat_id  UUID          NOT NULL REFERENCES venues_seats (id),
    reservation_id UUID         REFERENCES reservations (id),
    price          NUMERIC(12,2) NOT NULL,
    status         VARCHAR(20)   NOT NULL
);
