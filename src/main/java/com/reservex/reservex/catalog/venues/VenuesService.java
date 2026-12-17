package com.reservex.reservex.catalog.venues;

import com.reservex.reservex.model.VenuesEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VenuesService {

    private final VenuesRepository venuesRepository;
    private final VenuesMapper venuesMapper;

    public List<VenuesDto> getAllVenues() {
        return venuesRepository.findAll().stream().map(venuesMapper::toDto).toList();
    }

    public ResponseEntity<VenuesDto> createVenue(CreateVenueRequest request, UUID organizerId) {
        VenuesEntity venue = new VenuesEntity();
        venue.setId(UUID.randomUUID());
        venue.setOrganizerId(organizerId);
        venue.setName(request.name());
        venue.setAddress(request.address());
        venue.setCity(request.city());
        venue.setCountry(request.country());

        VenuesDto createdVenue = venuesMapper.toDto(venuesRepository.save(venue));
        return ResponseEntity.status(HttpStatus.CREATED).body(createdVenue);
    }

    public ResponseEntity<VenuesDto> changeVenue(UUID id, Map<String, String> request, Authentication authentication) {
        VenuesEntity venue = findManageableVenue(id, authentication);
        if (request.containsKey("name")) {
            venue.setName(request.get("name"));
        }
        if (request.containsKey("address")) {
            venue.setAddress(request.get("address"));
        }
        if (request.containsKey("city")) {
            venue.setCity(request.get("city"));
        }
        if (request.containsKey("country")) {
            venue.setCountry(request.get("country"));
        }

        VenuesDto changedVenue = venuesMapper.toDto(venuesRepository.save(venue));
        return ResponseEntity.ok(changedVenue);
    }

    public ResponseEntity<Void> deleteVenue(UUID id, Authentication authentication) {
        VenuesEntity venue = findManageableVenue(id, authentication);
        venuesRepository.delete(venue);
        return ResponseEntity.noContent().build();
    }

    public VenuesEntity findManageableVenue(UUID id, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UUID userId)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        VenuesEntity venue = venuesRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Venue not found"));
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        if (!isAdmin && !userId.equals(venue.getOrganizerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot manage a venue that isn't yours");
        }
        return venue;
    }

}
