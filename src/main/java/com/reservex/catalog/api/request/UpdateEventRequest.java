package com.reservex.catalog.api.request;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class UpdateEventRequest {
    @JsonSetter(value = "venue_id", nulls = Nulls.FAIL)
    private UUID venueId;

    @JsonSetter(nulls = Nulls.FAIL)
    private String title;

    @JsonSetter(nulls = Nulls.FAIL)
    private String description;

    @JsonSetter(nulls = Nulls.FAIL)
    private String category;

    @JsonSetter(value = "starts_at", nulls = Nulls.FAIL)
    private Instant startsAt;

    @JsonSetter(value = "ends_at", nulls = Nulls.FAIL)
    private Instant endsAt;

    @JsonSetter(value = "sales_start_at", nulls = Nulls.FAIL)
    private Instant salesStartAt;

    @JsonSetter(value = "sales_end_at", nulls = Nulls.FAIL)
    private Instant salesEndAt;

    @JsonSetter(nulls = Nulls.FAIL)
    private String currency;

    @JsonAnySetter
    public void rejectUnknownField(String name, Object value) {
        throw new IllegalArgumentException("Unknown field: " + name);
    }
}
