package com.reservex.catalog.api.mapper;

import com.reservex.catalog.api.dto.EventDto;
import com.reservex.catalog.api.request.CreateEventRequest;
import com.reservex.catalog.api.request.UpdateEventRequest;
import com.reservex.catalog.application.EventDetails;
import com.reservex.catalog.domain.EventEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EventMapper {
    EventDto toDto(EventEntity event);

    EventDetails toDetails(CreateEventRequest request);

    EventDetails toDetails(UpdateEventRequest request);
}
