package com.example.azkireservationservice.reservation.infrastructure.persistence.repository;

import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.AvailableSlotEntity;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.ReservationEntity;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.ReservationStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {
    Optional<ReservationEntity> findByIdAndStatus(Long id, ReservationStatusEntity status);

    @Query(value = """
        SELECT *
        FROM reservations
        WHERE id = :id
          AND status = 'ACTIVE'
        FOR UPDATE
        """, nativeQuery = true)
    Optional<ReservationEntity> findActiveByIdForUpdate(@Param("id") Long id);

}
