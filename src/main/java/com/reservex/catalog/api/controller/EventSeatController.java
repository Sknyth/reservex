package com.reservex.catalog.api.controller;

import com.reservex.catalog.api.dto.EventSeatDto;
import com.reservex.catalog.api.mapper.EventSeatMapper;
import com.reservex.catalog.application.EventSeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events/{eventId}/seats")
@RequiredArgsConstructor
public class EventSeatController {
    private final EventSeatService eventSeatService;
    private final EventSeatMapper eventSeatMapper;

    @GetMapping
    public List<EventSeatDto> getAllSeats(@PathVariable("eventId") UUID eventId) {
        return eventSeatService.getAllSeats(eventId).stream()
                .map(eventSeatMapper::toDto)
                .toList();
    }
}
