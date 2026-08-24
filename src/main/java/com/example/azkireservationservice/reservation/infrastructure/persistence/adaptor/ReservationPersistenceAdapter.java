package com.example.azkireservationservice.reservation.infrastructure.persistence.adaptor;

import com.example.azkireservationservice.reservation.application.port.out.ReservationRepository;
import com.example.azkireservationservice.reservation.domain.model.Reservation;
import com.example.azkireservationservice.reservation.domain.model.ReservationStatus;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.ReservationEntity;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.ReservationStatusEntity;
import com.example.azkireservationservice.reservation.infrastructure.persistence.mapper.ReservationPersistenceMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class ReservationPersistenceAdapter implements ReservationRepository {

    private final com.example.azkireservationservice.reservation.infrastructure.persistence.repository.ReservationRepository reservationRepository;
    private final ReservationPersistenceMapper mapper;

    public ReservationPersistenceAdapter(
        com.example.azkireservationservice.reservation.infrastructure.persistence.repository.ReservationRepository reservationRepository, ReservationPersistenceMapper mapper
    ) {
        this.reservationRepository = reservationRepository;
        this.mapper = mapper;
    }

    @Override
    public Reservation saveActiveReservation(Long userId, Long slotId) {
        ReservationEntity reservationEntity = new ReservationEntity(
            userId,
            slotId,
            ReservationStatusEntity.ACTIVE
        );
        return mapper.toDomain(reservationRepository.save(reservationEntity));
    }

    @Override
    public Optional<Reservation> findActiveReservationById(Long reservationId) {
        return reservationRepository
            .findByIdAndStatus(reservationId, ReservationStatusEntity.ACTIVE)
            .map(mapper::toDomain);
    }

    @Override
    public Optional<Reservation> findActiveReservationByIdForUpdate(Long reservationId) {
        return reservationRepository
            .findActiveByIdForUpdate(reservationId)
            .map(mapper::toDomain);
    }

    @Override
    public void cancelReservation(Long reservationId) {
        ReservationEntity reservationEntity = reservationRepository
            .findActiveByIdForUpdate(reservationId)
            .orElseThrow();

        reservationEntity.cancel(LocalDateTime.now());
        reservationRepository.saveAndFlush(reservationEntity);
    }
}
