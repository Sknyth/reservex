package com.reservex.booking.application;

import com.reservex.booking.domain.ReservationEntity;
import com.reservex.booking.domain.ReservationItemEntity;
import com.reservex.booking.domain.ReservationStatus;
import com.reservex.booking.infrastructure.ReservationItemRepository;
import com.reservex.booking.infrastructure.ReservationRepository;
import com.reservex.catalog.application.EventSeatService;
import com.reservex.catalog.domain.EventSeatEntity;
import com.reservex.catalog.domain.EventSeatStatus;
import com.reservex.catalog.domain.EventStatus;
import com.reservex.shared.exception.ApplicationException;
import com.reservex.shared.exception.ApplicationException.Reason;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private static final Duration HOLD_DURATION = Duration.ofMinutes(15);
    private static final BigDecimal MAX_TOTAL_AMOUNT = new BigDecimal("9999999999.99");

    private final EventSeatService eventSeatService;
    private final ReservationRepository reservationRepository;
    private final ReservationItemRepository reservationItemRepository;

    public List<ReservationEntity> getAllReservations(UUID userId) {
        return reservationRepository.findAllByUserIdOrderByCreatedAtDescIdDesc(userId);
    }

    public ReservationEntity getReservation(UUID id, UUID userId) {
        return reservationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ApplicationException(Reason.NOT_FOUND, "Reservation not found"));
    }

    public boolean hasReservationsForEvent(UUID eventId) {
        return reservationRepository.existsByEventId(eventId);
    }

    @Transactional
    public ReservationEntity createReservation(UUID userId, UUID eventId, List<UUID> eventSeatIds) {
        Set<UUID> seatIds = new HashSet<>(eventSeatIds);
        if (seatIds.isEmpty() || seatIds.contains(null) || seatIds.size() != eventSeatIds.size()) {
            throw new ApplicationException(Reason.INVALID_INPUT, "Select a non-empty list of distinct event seats");
        }

        var event = eventSeatService.lockEvent(eventId);
        Instant now = Instant.now();
        if (event.getStatus() != EventStatus.PUBLISHED || now.isBefore(event.getSalesStartAt())
                || !now.isBefore(event.getSalesEndAt()) || !now.isBefore(event.getEndsAt())) {
            throw new ApplicationException(Reason.CONFLICT, "Event is not open for reservations");
        }

        List<EventSeatEntity> seats = eventSeatService.getSeatsForReservation(eventId, seatIds);
        if (seats.size() != seatIds.size()) {
            throw new ApplicationException(Reason.INVALID_INPUT, "Every selected seat must belong to the event");
        }
        releaseExpiredHolds(eventId, seats, now);
        if (seats.stream().anyMatch(seat -> seat.getStatus() != EventSeatStatus.AVAILABLE || seat.getReservationId() != null)) {
            throw new ApplicationException(Reason.CONFLICT, "One or more selected seats are unavailable");
        }

        BigDecimal totalAmount = seats.stream().map(EventSeatEntity::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalAmount.compareTo(MAX_TOTAL_AMOUNT) > 0) {
            throw new ApplicationException(Reason.INVALID_INPUT, "Reservation total exceeds the maximum amount");
        }

        UUID reservationId = UUID.randomUUID();
        ReservationEntity reservation = new ReservationEntity();
        reservation.setId(reservationId);
        reservation.setUserId(userId);
        reservation.setEventId(eventId);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setTotalAmount(totalAmount);
        reservation.setCurrency(event.getCurrency());
        reservation.setExpiresAt(now.plus(HOLD_DURATION));
        ReservationEntity saved = reservationRepository.saveAndFlush(reservation);

        List<ReservationItemEntity> items = new ArrayList<>(seats.size());
        for (EventSeatEntity seat : seats) {
            seat.setStatus(EventSeatStatus.HELD);
            seat.setReservationId(reservationId);
            items.add(new ReservationItemEntity(UUID.randomUUID(), reservationId, seat.getId(), seat.getPrice()));
        }
        reservationItemRepository.saveAll(items);
        return saved;
    }

    @Transactional
    public ReservationEntity cancelReservation(UUID id, UUID userId) {
        UUID eventId = reservationRepository.findEventIdByIdAndUserId(id, userId)
                .orElseThrow(() -> new ApplicationException(Reason.NOT_FOUND, "Reservation not found"));
        eventSeatService.lockEvent(eventId);
        ReservationEntity reservation = getReservation(id, userId);

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            return reservation;
        }
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ApplicationException(Reason.CONFLICT, "Only pending reservations can be cancelled");
        }

        eventSeatService.releaseHeldSeats(eventId, Set.of(id));
        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservation;
    }

    private void releaseExpiredHolds(UUID eventId, List<EventSeatEntity> seats, Instant now) {
        Set<UUID> holdIds = new HashSet<>();
        for (EventSeatEntity seat : seats) {
            if (seat.getStatus() == EventSeatStatus.HELD && seat.getReservationId() != null) {
                holdIds.add(seat.getReservationId());
            }
        }
        if (holdIds.isEmpty()) {
            return;
        }

        Set<UUID> expiredIds = new HashSet<>();
        for (ReservationEntity hold : reservationRepository.findAllById(holdIds)) {
            if (eventId.equals(hold.getEventId()) && (hold.getStatus() == ReservationStatus.EXPIRED
                    || hold.getStatus() == ReservationStatus.PENDING && !now.isBefore(hold.getExpiresAt()))) {
                hold.setStatus(ReservationStatus.EXPIRED);
                expiredIds.add(hold.getId());
            }
        }
        if (!expiredIds.isEmpty()) {
            eventSeatService.releaseHeldSeats(eventId, expiredIds);
        }
    }
}
