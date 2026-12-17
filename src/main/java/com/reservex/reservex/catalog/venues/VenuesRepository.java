package com.reservex.reservex.catalog.venues;

import com.reservex.reservex.model.VenuesEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VenuesRepository extends JpaRepository<VenuesEntity, UUID> {
}
