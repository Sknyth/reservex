CREATE TABLE venues_seats
(
    id            UUID PRIMARY KEY,
    venue_id      UUID NOT NULL REFERENCES venues (id),
    section       VARCHAR(50) NOT NULL,
    row_number    INTEGER NOT NULL,
    seat_number   INTEGER NOT NULL,
    category      VARCHAR(50) NOT NULL,
    CONSTRAINT uq_venues_seats_position UNIQUE (venue_id, section, row_number, seat_number)
);
