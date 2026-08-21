package com.example.azkireservationservice.reservation.infrastructure.persistence.repository;

import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.AvailableSlotEntity;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.ReservationStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AvailableSlotRepository extends JpaRepository<AvailableSlotEntity, Long> {

    @Query(value = "")
    Optional<AvailableSlotEntity> findNearestAvailableSlotForUpdate(
        @Param("referenceTime")LocalDateTime referenceTime
        );

    @Modifying
    @Query(value = "")
    void markReserved(@Param("slotId")  Long slotId);

    @Modifying
    @Query(value = "")
    void markAvailable(@Param("slotId")  Long slotId);
}
