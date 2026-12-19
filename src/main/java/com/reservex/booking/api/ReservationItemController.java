package com.reservex.booking.api;

import com.reservex.booking.application.ReservationItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations/{reservationId}/items")
@RequiredArgsConstructor
public class ReservationItemController {
    private final ReservationItemService reservationItemService;
}
