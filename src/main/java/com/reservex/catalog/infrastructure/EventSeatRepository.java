package com.reservex.catalog.infrastructure;

import com.reservex.catalog.domain.EventSeatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EventSeatRepository extends JpaRepository<EventSeatEntity, UUID> {
    List<EventSeatEntity> findAllByEventId(UUID eventId);

    boolean existsByEventId(UUID eventId);
}
