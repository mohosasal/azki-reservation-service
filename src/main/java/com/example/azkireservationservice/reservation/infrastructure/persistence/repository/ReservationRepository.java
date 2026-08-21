package com.example.azkireservationservice.reservation.infrastructure.persistence.repository;

import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.AvailableSlotEntity;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.ReservationEntity;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.ReservationStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {
    Optional<ReservationEntity> findByIdAndStatus(Long id, ReservationStatusEntity status);

}
