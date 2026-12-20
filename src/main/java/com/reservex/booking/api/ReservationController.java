package com.reservex.booking.api;

import com.reservex.booking.application.ReservationService;
import com.reservex.shared.exception.ApplicationException;
import com.reservex.shared.exception.ApplicationException.Reason;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationService reservationService;
    private final ReservationMapper reservationMapper;

    @GetMapping
    public List<ReservationDto> getAllReservations(@AuthenticationPrincipal UUID userId) {
        return reservationService.getAllReservations(requireUserId(userId)).stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationDto> getReservation(
            @PathVariable("id") UUID id,
            @AuthenticationPrincipal UUID userId
    ) {
        var reservation = reservationService.getReservation(id, requireUserId(userId));
        return ResponseEntity.ok(reservationMapper.toDto(reservation));
    }

    @PostMapping
    public ResponseEntity<ReservationDto> createReservation(
            @Valid @RequestBody CreateReservationRequest request,
            @AuthenticationPrincipal UUID userId
    ) {
        var reservation = reservationService.createReservation(requireUserId(userId), request.eventId(), request.eventSeatIds());
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationMapper.toDto(reservation));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ReservationDto> cancelReservation(
            @PathVariable("id") UUID id,
            @AuthenticationPrincipal UUID userId
    ) {
        var reservation = reservationService.cancelReservation(id, requireUserId(userId));
        return ResponseEntity.ok(reservationMapper.toDto(reservation));
    }

    private static UUID requireUserId(UUID userId) {
        if (userId == null) {
            throw new ApplicationException(Reason.AUTHENTICATION_REQUIRED, "Request failed");
        }
        return userId;
    }
}
