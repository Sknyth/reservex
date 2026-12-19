package com.reservex.catalog.application;

import com.reservex.catalog.domain.EventSeatEntity;
import com.reservex.catalog.infrastructure.EventSeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventSeatService {
    private final EventSeatRepository eventSeatRepository;
    private final EventService eventService;

    public List<EventSeatEntity> getAllSeats(UUID eventId) {
        eventService.getEvent(eventId);
        return eventSeatRepository.findAllByEventId(eventId);
    }
}
