package com.reservex.catalog.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.reservex.catalog.domain.EventStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record EventDto(
        @NotNull UUID id,
        @NotNull @JsonProperty("organizer_id") UUID organizerId,
        @NotNull @JsonProperty("venue_id") UUID venueId,
        @NotNull @Size(max = 200) String title,
        @NotNull String description,
        @NotNull @Size(max = 50) String category,
        @NotNull @JsonProperty("starts_at") Instant startsAt,
        @NotNull @JsonProperty("ends_at") Instant endsAt,
        @NotNull @JsonProperty("sales_start_at") Instant salesStartAt,
        @NotNull @JsonProperty("sales_end_at") Instant salesEndAt,
        @NotNull EventStatus status,
        @NotNull @Size(min = 3, max = 3) String currency,
        @NotNull Long version,
        @NotNull Instant createdAt,
        @NotNull Instant updatedAt
) {}
