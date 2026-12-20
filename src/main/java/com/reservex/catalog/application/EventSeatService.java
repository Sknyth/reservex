package com.reservex.catalog.application;

import com.reservex.catalog.domain.EventEntity;
import com.reservex.catalog.domain.EventSeatEntity;
import com.reservex.catalog.domain.EventSeatStatus;
import com.reservex.catalog.infrastructure.EventRepository;
import com.reservex.catalog.infrastructure.EventSeatRepository;
import com.reservex.shared.exception.ApplicationException;
import com.reservex.shared.exception.ApplicationException.Reason;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventSeatService {
    private final EventSeatRepository eventSeatRepository;
    private final EventRepository eventRepository;

    public List<EventSeatEntity> getAllSeats(UUID eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ApplicationException(Reason.NOT_FOUND, "Event not found");
        }
        return eventSeatRepository.findAllByEventId(eventId);
    }

    public EventEntity lockEvent(UUID eventId) {
        return eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new ApplicationException(Reason.NOT_FOUND, "Event not found"));
    }

    boolean hasSeats(UUID eventId) {
        return eventSeatRepository.existsByEventId(eventId);
    }

    public List<EventSeatEntity> getSeatsForReservation(UUID eventId, Set<UUID> seatIds) {
        return eventSeatRepository.findAllByEventIdAndIdIn(eventId, seatIds);
    }

    public void releaseHeldSeats(UUID eventId, Set<UUID> reservationIds) {
        for (EventSeatEntity seat : eventSeatRepository.findAllByEventIdAndStatusAndReservationIdIn(
                eventId, EventSeatStatus.HELD, reservationIds)) {
            seat.setReservationId(null);
            seat.setStatus(EventSeatStatus.AVAILABLE);
        }
    }
}
