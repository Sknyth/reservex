package com.reservex.booking.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.reservex.booking.domain.ReservationStatus;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ReservationDto(
        @NotNull UUID id,
        @NotNull @JsonProperty("user_id") UUID userId,
        @NotNull @JsonProperty("event_id") UUID eventId,
        @NotNull ReservationStatus status,
        @NotNull @Digits(integer = 10, fraction = 2) @JsonProperty("total_amount") BigDecimal totalAmount,
        @NotNull @Size(min = 3, max = 3) String currency,
        @NotNull @JsonProperty("expires_at") Instant expiresAt,
        @JsonProperty("confirmed_at") Instant confirmedAt,
        @NotNull Instant createdAt,
        @NotNull Instant updatedAt
) {}
