package com.reservex.catalog.api.controller;

import com.reservex.catalog.api.dto.VenuesSeatsDto;
import com.reservex.catalog.api.request.CreateVenueSeatRequest;
import com.reservex.catalog.application.VenuesSeatsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/venues/{id}/seats")
@RequiredArgsConstructor
public class VenuesSeatsController {

    private final VenuesSeatsService venuesSeatsService;

    @PostMapping
    public ResponseEntity<VenuesSeatsDto> createSeat(@PathVariable("id") UUID venueId,
                                                    @Valid @RequestBody CreateVenueSeatRequest request,
                                                    Authentication authentication) {
        VenuesSeatsDto createdSeat = venuesSeatsService.createSeat(venueId, request, authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdSeat);
    }
}
