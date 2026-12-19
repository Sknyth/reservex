package com.reservex.catalog.api.controller;

import com.reservex.catalog.api.dto.VenuesDto;
import com.reservex.catalog.api.request.CreateVenueRequest;
import com.reservex.catalog.application.VenuesService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/venues")
@RequiredArgsConstructor
public class VenuesController {

    private final VenuesService venuesService;


    @GetMapping("/getAll")
    public List<VenuesDto> getAllVenues() {
        return venuesService.getAllVenues();
    }

    @PostMapping("/create")
    public ResponseEntity<VenuesDto> createVenue(@Valid @RequestBody CreateVenueRequest request,
                                                 @AuthenticationPrincipal UUID organizerId) {
        if (organizerId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return venuesService.createVenue(request, organizerId);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<VenuesDto> changeVenue(
            @PathVariable("id") UUID id,
            @RequestBody @NotEmpty Map<@Pattern(regexp = "name|address|city|country") String, @NotBlank String> request,
            Authentication authentication) {
        return venuesService.changeVenue(id, request, authentication);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteVenue(@PathVariable("id") UUID id,
                                            Authentication authentication) {
        return venuesService.deleteVenue(id, authentication);
    }

}
