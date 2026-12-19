package com.reservex.catalog.application;

import com.reservex.catalog.api.dto.VenuesSeatsDto;
import com.reservex.catalog.api.mapper.VenuesSeatsMapper;
import com.reservex.catalog.api.request.CreateVenueSeatRequest;
import com.reservex.catalog.domain.VenuesSeatsEntity;
import com.reservex.catalog.infrastructure.VenuesSeatsRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VenuesSeatsService {

    private final VenuesService venuesService;
    private final VenuesSeatsRepository venuesSeatsRepository;
    private final VenuesSeatsMapper venuesSeatsMapper;

    public VenuesSeatsDto createSeat(UUID venueId, CreateVenueSeatRequest request, Authentication authentication) {
        venuesService.findManageableVenue(venueId, authentication);

        VenuesSeatsEntity seat = new VenuesSeatsEntity();
        seat.setId(UUID.randomUUID());
        seat.setUserId((UUID) authentication.getPrincipal());
        seat.setVenueId(venueId);
        seat.setSection(request.section());
        seat.setRowNumber(request.rowNumber());
        seat.setSeatNumber(request.seatNumber());
        seat.setCategory(request.category());

        try {
            return venuesSeatsMapper.toDto(venuesSeatsRepository.saveAndFlush(seat));
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException violation
                    && "uq_venues_seats_position".equals(violation.getConstraintName())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Seat already exists", exception);
            }
            throw exception;
        }
    }
}
