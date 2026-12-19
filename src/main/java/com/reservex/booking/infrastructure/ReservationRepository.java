package com.reservex.booking.infrastructure;

import com.reservex.booking.domain.ReservationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReservationRepository extends JpaRepository<ReservationEntity, UUID> {
    boolean existsByEventId(UUID eventId);
}
