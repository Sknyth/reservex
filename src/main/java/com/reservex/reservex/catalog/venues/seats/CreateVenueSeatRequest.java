package com.reservex.reservex.catalog.venues.seats;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.reservex.reservex.model.enums.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateVenueSeatRequest(
        @NotBlank @Size(max = 50) String section,
        @NotNull @Positive @JsonProperty("row_number") Integer rowNumber,
        @NotNull @Positive @JsonProperty("seat_number") Integer seatNumber,
        @NotNull Category category
) {
    @JsonAnySetter
    public void rejectUnknownField(String name, Object value) {
        throw new IllegalArgumentException("Unknown field: " + name);
    }
}
