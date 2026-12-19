package com.reservex.catalog.api.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.UUID;

public record CreateEventRequest(
        @JsonProperty("venue_id") UUID venueId,
        String title,
        String description,
        String category,
        @JsonProperty("starts_at") Instant startsAt,
        @JsonProperty("ends_at") Instant endsAt,
        @JsonProperty("sales_start_at") Instant salesStartAt,
        @JsonProperty("sales_end_at") Instant salesEndAt,
        String currency
) {}
