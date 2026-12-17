package com.reservex.reservex.catalog.venues;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public record VenuesDto (
        @NotNull
        UUID id,

        @JsonProperty("organizer_id") UUID organizerId,

        @NotBlank
        String name,

        @NotBlank
        String address,

        @NotBlank
        String city,

        @NotBlank
        String country,

        @NotNull
        Instant createdAt,

        @NotNull
        Instant updatedAt
) {}
