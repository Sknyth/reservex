package com.reservex.reservex.catalog.venues.seats;

import com.reservex.reservex.model.VenuesSeatsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VenuesSeatsRepository extends JpaRepository<VenuesSeatsEntity, UUID> {
}
