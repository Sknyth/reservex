package com.reservex.reservex.catalog.venues;

import com.reservex.reservex.model.VenuesEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VenuesMapper {
    VenuesDto toDto(VenuesEntity venue);
}
