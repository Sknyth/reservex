package com.reservex.reservex.catalog.venues.seats;

import com.reservex.reservex.model.VenuesSeatsEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VenuesSeatsMapper {
    VenuesSeatsDto toDto(VenuesSeatsEntity seat);
}
