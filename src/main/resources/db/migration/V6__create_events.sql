CREATE TABLE events
(
    id             UUID PRIMARY KEY,
    organizer_id   UUID         NOT NULL REFERENCES users (id),
    venue_id       UUID         NOT NULL REFERENCES venues (id),
    title          VARCHAR(200) NOT NULL,
    description    TEXT         NOT NULL,
    category       VARCHAR(50)  NOT NULL,
    starts_at      TIMESTAMPTZ  NOT NULL,
    ends_at        TIMESTAMPTZ  NOT NULL,
    sales_start_at TIMESTAMPTZ  NOT NULL,
    sales_end_at   TIMESTAMPTZ  NOT NULL,
    status         VARCHAR(30)  NOT NULL,
    currency       CHAR(3)      NOT NULL,
    version        BIGINT       NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL,
    updated_at     TIMESTAMPTZ  NOT NULL
);
