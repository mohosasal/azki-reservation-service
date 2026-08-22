package com.example.azkireservationservice.reservation.infrastructure.persistence.adaptor;

import com.example.azkireservationservice.reservation.application.port.out.ReservationRepository;
import com.example.azkireservationservice.reservation.domain.model.Reservation;
import com.example.azkireservationservice.reservation.domain.model.ReservationStatus;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.ReservationEntity;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.ReservationStatusEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class ReservationPersistenceAdapter implements ReservationRepository {

    private final com.example.azkireservationservice.reservation.infrastructure.persistence.repository.ReservationRepository reservationRepository;

    public ReservationPersistenceAdapter(
        com.example.azkireservationservice.reservation.infrastructure.persistence.repository.ReservationRepository reservationRepository
    ) {
        this.reservationRepository = reservationRepository;
    }

    @Override
    public Reservation saveActiveReservation(Long userId, Long slotId) {
        ReservationEntity reservationEntity = new ReservationEntity(
            userId,
            slotId,
            ReservationStatusEntity.ACTIVE
        );
        return toDomain(reservationRepository.save(reservationEntity));
    }

    @Override
    public Optional<Reservation> findActiveReservationById(Long reservationId) {
        return reservationRepository
            .findByIdAndStatus(reservationId, ReservationStatusEntity.ACTIVE)
            .map(this::toDomain);
    }

    @Override
    public void cancelReservation(Long reservationId) {
        ReservationEntity reservationEntity = reservationRepository
            .findByIdAndStatus(reservationId, ReservationStatusEntity.ACTIVE)
            .orElseThrow();

        reservationEntity.cancel(LocalDateTime.now());
        reservationRepository.save(reservationEntity);
    }

    private Reservation toDomain(ReservationEntity reservationEntity) {
        return new Reservation(
            reservationEntity.getId(),
            reservationEntity.getUserId(),
            reservationEntity.getSlotId(),
            ReservationStatus.valueOf(reservationEntity.getReservationStatus().name()),
            reservationEntity.getCreatedAt(),
            reservationEntity.getCancelledAt()
        );
    }
}
