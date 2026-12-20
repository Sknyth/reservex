package com.reservex.catalog.infrastructure;

import com.reservex.catalog.domain.EventSeatEntity;
import com.reservex.catalog.domain.EventSeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface EventSeatRepository extends JpaRepository<EventSeatEntity, UUID> {
    List<EventSeatEntity> findAllByEventId(UUID eventId);

    List<EventSeatEntity> findAllByEventIdAndIdIn(UUID eventId, Set<UUID> seatIds);

    List<EventSeatEntity> findAllByEventIdAndStatusAndReservationIdIn(
            UUID eventId, EventSeatStatus status, Set<UUID> reservationIds);

    boolean existsByEventId(UUID eventId);
}
