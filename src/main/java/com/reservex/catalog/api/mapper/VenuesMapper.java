package com.reservex.catalog.api.mapper;

import com.reservex.catalog.api.dto.VenuesDto;
import com.reservex.catalog.domain.VenuesEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VenuesMapper {
    VenuesDto toDto(VenuesEntity venue);
}
