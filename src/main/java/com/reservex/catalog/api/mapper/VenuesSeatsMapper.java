package com.reservex.catalog.api.mapper;

import com.reservex.catalog.api.dto.VenuesSeatsDto;
import com.reservex.catalog.domain.VenuesSeatsEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VenuesSeatsMapper {
    VenuesSeatsDto toDto(VenuesSeatsEntity seat);
}
