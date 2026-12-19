package com.reservex.catalog.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.reservex.catalog.domain.EventSeatStatus;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record EventSeatDto(
        @NotNull UUID id,
        @NotNull @JsonProperty("event_id") UUID eventId,
        @NotNull @JsonProperty("venue_seat_id") UUID venueSeatId,
        @JsonProperty("reservation_id") UUID reservationId,
        @NotNull @Digits(integer = 10, fraction = 2) BigDecimal price,
        @NotNull EventSeatStatus status
) {}
