package com.azki.reservation.application.port.out;

import com.azki.reservation.domain.model.Reservation;

import java.util.Optional;

public interface ReservationRepository {
    Reservation saveActiveReservation(Long userId, Long slotId);
    Optional<Reservation> findActiveReservationById(Long reservationId);
    Optional<Reservation> cancelActiveReservation(Long reservationId);
}
