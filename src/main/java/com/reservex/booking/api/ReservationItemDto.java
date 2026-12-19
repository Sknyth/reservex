package com.reservex.booking.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record ReservationItemDto(
        @NotNull UUID id,
        @NotNull @JsonProperty("reservation_id") UUID reservationId,
        @NotNull @JsonProperty("event_seat_id") UUID eventSeatId,
        @NotNull @Digits(integer = 10, fraction = 2) @JsonProperty("unit_price") BigDecimal unitPrice
) {}
