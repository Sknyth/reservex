package com.reservex.catalog.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.reservex.catalog.domain.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record VenuesSeatsDto(
        @NotNull UUID id,
        @JsonProperty("user_id") UUID userId,
        @NotNull @JsonProperty("venue_id") UUID venueId,
        @NotBlank String section,
        @NotNull @JsonProperty("row_number") Integer rowNumber,
        @NotNull @JsonProperty("seat_number") Integer seatNumber,
        @NotNull Category category
) {}
