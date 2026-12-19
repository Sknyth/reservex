package com.reservex.booking.application;

import com.reservex.booking.api.ReservationItemMapper;
import com.reservex.booking.infrastructure.ReservationItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReservationItemService {
    private final ReservationItemRepository reservationItemRepository;
    private final ReservationItemMapper reservationItemMapper;
}
