package com.reservex.catalog.api.controller;

import com.reservex.catalog.api.dto.EventDto;
import com.reservex.catalog.api.mapper.EventMapper;
import com.reservex.catalog.api.request.CreateEventRequest;
import com.reservex.catalog.api.request.UpdateEventRequest;
import com.reservex.catalog.application.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService eventService;
    private final EventMapper eventMapper;

    @GetMapping
    public List<EventDto> getAllEvents() {
        return eventService.getAllEvents().stream().map(eventMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDto> getEvent(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(eventMapper.toDto(eventService.getEvent(id)));
    }

    @PostMapping
    public ResponseEntity<EventDto> createEvent(
            @RequestBody CreateEventRequest request,
            Authentication authentication
    ) {
        var event = eventService.createEvent(eventMapper.toDetails(request), authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(eventMapper.toDto(event));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<EventDto> updateEvent(
            @PathVariable("id") UUID id,
            @RequestBody UpdateEventRequest request,
            Authentication authentication
    ) {
        var event = eventService.updateEvent(id, eventMapper.toDetails(request), authentication);
        return ResponseEntity.ok(eventMapper.toDto(event));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable("id") UUID id, Authentication authentication) {
        eventService.deleteEvent(id, authentication);
        return ResponseEntity.noContent().build();
    }
}
