package com.reservex.booking.infrastructure;

import com.reservex.booking.domain.ReservationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<ReservationEntity, UUID> {
    List<ReservationEntity> findAllByUserIdOrderByCreatedAtDescIdDesc(UUID userId);

    Optional<ReservationEntity> findByIdAndUserId(UUID id, UUID userId);

    @Query("select r.eventId from ReservationEntity r where r.id = :id and r.userId = :userId")
    Optional<UUID> findEventIdByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);

    boolean existsByEventId(UUID eventId);
}
