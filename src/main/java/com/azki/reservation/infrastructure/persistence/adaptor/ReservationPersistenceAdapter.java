package com.azki.reservation.infrastructure.persistence.adaptor;

import com.azki.reservation.application.port.out.ReservationRepository;
import com.azki.reservation.domain.model.Reservation;
import com.azki.reservation.infrastructure.persistence.entity.ReservationEntity;
import com.azki.reservation.infrastructure.persistence.entity.ReservationStatusEntity;
import com.azki.reservation.infrastructure.persistence.mapper.ReservationPersistenceMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class ReservationPersistenceAdapter implements ReservationRepository {

    private final com.azki.reservation.infrastructure.persistence.repository.ReservationRepository reservationRepository;
    private final ReservationPersistenceMapper mapper;

    public ReservationPersistenceAdapter(
        com.azki.reservation.infrastructure.persistence.repository.ReservationRepository reservationRepository, ReservationPersistenceMapper mapper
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
    public Optional<Reservation> cancelActiveReservation(Long reservationId) {
        return reservationRepository
            .findActiveByIdForUpdate(reservationId)
            .map(reservationEntity -> {
                reservationEntity.cancel(LocalDateTime.now());
                return mapper.toDomain(reservationRepository.saveAndFlush(reservationEntity));
            });
    }
}
