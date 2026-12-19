package com.reservex.catalog.infrastructure;

import com.reservex.catalog.domain.VenuesSeatsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VenuesSeatsRepository extends JpaRepository<VenuesSeatsEntity, UUID> {
}
