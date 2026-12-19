package com.reservex.booking.api;

import com.reservex.booking.domain.ReservationEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReservationMapper {
    ReservationDto toDto(ReservationEntity reservation);
}
