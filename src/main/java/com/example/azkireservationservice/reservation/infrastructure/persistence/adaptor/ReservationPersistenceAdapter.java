package com.example.azkireservationservice.reservation.infrastructure.persistence.adaptor;

import com.example.azkireservationservice.reservation.application.port.out.ReservationRepository;
import com.example.azkireservationservice.reservation.domain.model.Reservation;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.ReservationEntity;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.ReservationStatusEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ReservationPersistenceAdapter implements ReservationRepository {

    private final ReservationRepository reservationRepository;

    public ReservationPersistenceAdapter(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Override
    public Reservation saveActiveReservation(Long userId, Long slotId) {
        ReservationEntity reservationEntity = new ReservationEntity(
            userId,
            slotId,
            ReservationStatusEntity.ACTIVE
        );
        return new Reservation(
            reservationEntity.getId(),
            reservationEntity.getUserId(),
            reservationEntity.getSlotId(),
            ReservationStatusEntity.valueOf(reservationEntity.getReservationStatus().name()),
            reservationEntity.getCreatedAt(),
            reservationEntity.getCancelledAt()
        );
    }

    @Override
    public Optional<Reservation> findActiveReservationById(Long reservationId) {
        return Optional.empty();
    }

    @Override
    public void cancelReservation(Long reservationId) {

    }
}
