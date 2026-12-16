package com.reservex.reservex.сatalog.venues;

import com.reservex.reservex.model.VenuesEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VenuesService {

    private static final Set<String> ALLOWED_FIELDS = Set.of("name", "address", "city", "country");

    private final VenuesRepository venuesRepository;

    public List<VenuesDto> getAllVenues() {
        return venuesRepository.findAll().stream().map(VenuesDto::fromEntity).toList();
    }

    public ResponseEntity<VenuesDto> createVenue(Map<String, String> request, UUID organizerId) {
        if (request == null || request.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one field is required");
        }
        rejectUnknownFields(request);

        VenuesEntity venue = new VenuesEntity();
        venue.setId(UUID.randomUUID());
        venue.setOrganizerId(organizerId);
        venue.setName(requiredField(request, "name"));
        venue.setAddress(requiredField(request, "address"));
        venue.setCity(requiredField(request, "city"));
        venue.setCountry(requiredField(request, "country"));

        VenuesDto createdVenue = VenuesDto.fromEntity(venuesRepository.save(venue));
        return ResponseEntity.status(HttpStatus.CREATED).body(createdVenue);
    }

    private static String requiredField(Map<String, String> request, String field) {
        String value = request.get(field);
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
        return value;
    }

    public ResponseEntity<VenuesDto> changeVenue(UUID id, Map<String, String> request, Authentication authentication) {
        if (request == null || request.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one field is required");
        }
        rejectUnknownFields(request);

        VenuesEntity venue = findManageableVenue(id, authentication);
        if (request.containsKey("name")) {
            venue.setName(requiredField(request, "name"));
        }
        if (request.containsKey("address")) {
            venue.setAddress(requiredField(request, "address"));
        }
        if (request.containsKey("city")) {
            venue.setCity(requiredField(request, "city"));
        }
        if (request.containsKey("country")) {
            venue.setCountry(requiredField(request, "country"));
        }

        VenuesDto changedVenue = VenuesDto.fromEntity(venuesRepository.save(venue));
        return ResponseEntity.ok(changedVenue);
    }

    private static void rejectUnknownFields(Map<String, String> request) {
        if (!ALLOWED_FIELDS.containsAll(request.keySet())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown field in request body");
        }
    }

    public ResponseEntity<Void> deleteVenue(UUID id, Authentication authentication) {
        VenuesEntity venue = findManageableVenue(id, authentication);
        venuesRepository.delete(venue);
        return ResponseEntity.noContent().build();
    }

    private VenuesEntity findManageableVenue(UUID id, Authentication authentication) {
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
