package com.reservex.catalog.application;

import com.reservex.booking.application.ReservationService;
import com.reservex.catalog.domain.EventEntity;
import com.reservex.catalog.domain.EventStatus;
import com.reservex.catalog.infrastructure.EventRepository;
import com.reservex.catalog.infrastructure.EventSeatRepository;
import com.reservex.shared.exception.ApplicationException;
import com.reservex.shared.exception.ApplicationException.Reason;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository eventRepository;
    private final VenuesService venuesService;
    private final EventSeatRepository eventSeatRepository;
    private final ReservationService reservationService;
    private final Validator validator;

    public List<EventEntity> getAllEvents() {
        return eventRepository.findAll();
    }

    public EventEntity getEvent(UUID id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(Reason.NOT_FOUND, "Event not found"));
    }

    public EventEntity createEvent(EventDetails details, Authentication authentication) {
        validateDetails(details, "Invalid request");
        venuesService.findManageableVenue(details.venueId(), authentication);

        EventEntity event = new EventEntity();
        event.setId(UUID.randomUUID());
        event.setOrganizerId((UUID) authentication.getPrincipal());
        event.setStatus(EventStatus.DRAFT);
        applyDetails(event, details);

        return eventRepository.save(event);
    }

    @Transactional
    public EventEntity updateEvent(UUID id, EventDetails changes, Authentication authentication) {
        EventEntity event = findManageableEvent(id, authentication);
        EventDetails details = new EventDetails(
                Objects.requireNonNullElse(changes.venueId(), event.getVenueId()),
                Objects.requireNonNullElse(changes.title(), event.getTitle()),
                Objects.requireNonNullElse(changes.description(), event.getDescription()),
                Objects.requireNonNullElse(changes.category(), event.getCategory()),
                Objects.requireNonNullElse(changes.startsAt(), event.getStartsAt()),
                Objects.requireNonNullElse(changes.endsAt(), event.getEndsAt()),
                Objects.requireNonNullElse(changes.salesStartAt(), event.getSalesStartAt()),
                Objects.requireNonNullElse(changes.salesEndAt(), event.getSalesEndAt()),
                Objects.requireNonNullElse(changes.currency(), event.getCurrency())
        );
        validateDetails(details, "Invalid event details");

        if (!details.venueId().equals(event.getVenueId())) {
            venuesService.findManageableVenue(details.venueId(), authentication);
            if (eventSeatRepository.existsByEventId(id)) {
                throw new ApplicationException(Reason.CONFLICT, "Event already has seats");
            }
        }
        if (!details.currency().equals(event.getCurrency()) && reservationService.hasReservationsForEvent(id)) {
            throw new ApplicationException(Reason.CONFLICT, "Event already has reservations");
        }

        applyDetails(event, details);
        try {
            eventRepository.flush();
        } catch (OptimisticLockingFailureException exception) {
            throw new ApplicationException(Reason.CONFLICT, "Event was updated by another request", exception);
        }
        return event;
    }

    @Transactional
    public void deleteEvent(UUID id, Authentication authentication) {
        EventEntity event = findManageableEvent(id, authentication);
        try {
            eventRepository.delete(event);
            eventRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ApplicationException(Reason.CONFLICT, "Event has seats or reservations", exception);
        } catch (OptimisticLockingFailureException exception) {
            throw new ApplicationException(Reason.CONFLICT, "Event was changed by another request", exception);
        }
    }

    private EventEntity findManageableEvent(UUID id, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UUID userId)) {
            throw new ApplicationException(Reason.AUTHENTICATION_REQUIRED, "Request failed");
        }

        EventEntity event = getEvent(id);
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        if (!isAdmin && !userId.equals(event.getOrganizerId())) {
            throw new ApplicationException(Reason.ACCESS_DENIED, "You cannot manage this event");
        }
        return event;
    }

    private void validateDetails(EventDetails details, String validationMessage) {
        if (!validator.validate(details).isEmpty()) {
            throw new ApplicationException(Reason.INVALID_INPUT, validationMessage);
        }
        if (!details.endsAt().isAfter(details.startsAt())) {
            throw new ApplicationException(Reason.INVALID_INPUT, "ends_at must be after starts_at");
        }
        if (!details.salesEndAt().isAfter(details.salesStartAt())) {
            throw new ApplicationException(Reason.INVALID_INPUT, "sales_end_at must be after sales_start_at");
        }
    }

    private static void applyDetails(EventEntity event, EventDetails details) {
        event.setVenueId(details.venueId());
        event.setTitle(details.title());
        event.setDescription(details.description());
        event.setCategory(details.category());
        event.setStartsAt(details.startsAt());
        event.setEndsAt(details.endsAt());
        event.setSalesStartAt(details.salesStartAt());
        event.setSalesEndAt(details.salesEndAt());
        event.setCurrency(details.currency());
    }
}
