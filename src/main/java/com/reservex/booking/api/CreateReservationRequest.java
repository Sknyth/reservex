package com.reservex.booking.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CreateReservationRequest(
        @NotNull @JsonProperty("event_id") UUID eventId,
        @NotEmpty @JsonProperty("event_seat_ids") List<@NotNull UUID> eventSeatIds
) {}
