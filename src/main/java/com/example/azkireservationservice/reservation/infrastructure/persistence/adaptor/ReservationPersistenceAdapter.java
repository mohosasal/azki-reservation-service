package com.example.azkireservationservice.reservation.infrastructure.persistence.adaptor;

import com.example.azkireservationservice.reservation.application.port.out.ReservationRepository;
import com.example.azkireservationservice.reservation.domain.model.Reservation;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ReservationPersistenceAdapter implements ReservationRepository {
    @Override
    public Reservation saveActiveReservation(Long userId, Long slotId) {
        return null;
    }

    @Override
    public Optional<Reservation> findActiveReservationById(Long reservationId) {
        return Optional.empty();
    }

    @Override
    public void cancelReservation(Long reservationId) {

    }
}
