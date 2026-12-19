package com.reservex.catalog.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record EventDetails(
        @NotNull UUID venueId,
        @NotBlank @Size(max = 200) String title,
        @NotBlank String description,
        @NotBlank @Size(max = 50) String category,
        @NotNull Instant startsAt,
        @NotNull Instant endsAt,
        @NotNull Instant salesStartAt,
        @NotNull Instant salesEndAt,
        @NotNull @Pattern(regexp = "[A-Z]{3}") String currency
) {}
