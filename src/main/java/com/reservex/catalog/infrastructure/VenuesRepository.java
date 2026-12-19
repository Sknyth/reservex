package com.reservex.catalog.infrastructure;

import com.reservex.catalog.domain.VenuesEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VenuesRepository extends JpaRepository<VenuesEntity, UUID> {
}
