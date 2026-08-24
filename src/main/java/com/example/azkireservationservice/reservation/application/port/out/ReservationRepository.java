package com.example.azkireservationservice.reservation.application.port.out;

import com.example.azkireservationservice.reservation.domain.model.Reservation;

import java.util.Optional;

public interface ReservationRepository {
    Reservation saveActiveReservation(Long userId, Long slotId);
    Optional<Reservation> findActiveReservationById(Long reservationId);
    Optional<Reservation> findActiveReservationByIdForUpdate(Long reservationId);
    void cancelReservation(Long reservationId);
}
