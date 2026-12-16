package com.reservex.reservex.сatalog.venues;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.reservex.reservex.model.UserEntity;
import com.reservex.reservex.model.VenuesEntity;
import com.reservex.reservex.model.enums.Role;
import com.reservex.reservex.user.UserDto;

import java.time.Instant;
import java.util.UUID;

public record VenuesDto (
        UUID id,
        @JsonProperty("organizer_id") UUID organizerId,
        String name,
        String address,
        String city,
        String country,
        Instant createdAt,
        Instant updatedAt
) {
    public static VenuesDto fromEntity(VenuesEntity venues) {
        return new VenuesDto(
                venues.getId(),
                venues.getOrganizerId(),
                venues.getName(),
                venues.getAddress(),
                venues.getCity(),
                venues.getCountry(),
                venues.getCreatedAt(),
                venues.getUpdatedAt()
        );
    }
}
