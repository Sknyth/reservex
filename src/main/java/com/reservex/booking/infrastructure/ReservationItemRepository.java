package com.reservex.booking.infrastructure;

import com.reservex.booking.domain.ReservationItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReservationItemRepository extends JpaRepository<ReservationItemEntity, UUID> {
}
