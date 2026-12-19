package com.reservex.catalog.api.mapper;

import com.reservex.catalog.api.dto.EventSeatDto;
import com.reservex.catalog.domain.EventSeatEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EventSeatMapper {
    EventSeatDto toDto(EventSeatEntity seat);
}
