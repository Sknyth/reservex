CREATE TABLE venues
(
    id            UUID PRIMARY KEY,
    organizer_id  UUID REFERENCES users,
    name          VARCHAR(200) NOT NULL,
    address       VARCHAR(255) NOT NULL,
    city          VARCHAR(100) NOT NULL,
    country       VARCHAR(100) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL,
    updated_at    TIMESTAMPTZ  NOT NULL
);
