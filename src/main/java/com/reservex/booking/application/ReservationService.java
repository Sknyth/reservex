package com.reservex.booking.application;

import com.reservex.booking.api.ReservationMapper;
import com.reservex.booking.infrastructure.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;

    public boolean hasReservationsForEvent(UUID eventId) {
        return reservationRepository.existsByEventId(eventId);
    }
}
