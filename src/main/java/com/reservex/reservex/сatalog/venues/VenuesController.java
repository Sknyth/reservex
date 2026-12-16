package com.reservex.reservex.сatalog.venues;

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
    public ResponseEntity<VenuesDto> createVenue(@RequestBody Map<String, String> request,
                                                  @AuthenticationPrincipal UUID organizerId) {
        if (organizerId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return venuesService.createVenue(request, organizerId);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<VenuesDto> changeVenue(@PathVariable("id") UUID id,
                                                 @RequestBody Map<String, String> request,
                                                 Authentication authentication) {
        return venuesService.changeVenue(id, request, authentication);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteVenue(@PathVariable("id") UUID id,
                                            Authentication authentication) {
        return venuesService.deleteVenue(id, authentication);
    }
}
