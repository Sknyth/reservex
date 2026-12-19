package com.reservex.booking.api;

import com.reservex.booking.domain.ReservationItemEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReservationItemMapper {
    ReservationItemDto toDto(ReservationItemEntity item);
}
