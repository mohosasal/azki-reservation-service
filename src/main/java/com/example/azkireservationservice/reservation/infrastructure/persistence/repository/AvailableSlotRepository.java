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

    @Query(value = """
        SELECT *
        FROM available_slots
        WHERE is_reserved = false
            AND start_time >= :referenceTime
        ORDER BY start_time, id
        LIMIT 1
        FOR UPDATE SKIP LOCKED
""", nativeQuery = true)
    Optional<AvailableSlotEntity> findNearestAvailableSlotForUpdate(
        @Param("referenceTime")LocalDateTime referenceTime
        );

    @Modifying
    @Query("""
        UPDATE AvailableSlotEntity s
        SET s.isReserved = true
        WHERE s.id = :slotId
        """)
    void markReserved(@Param("slotId")  Long slotId);

    @Modifying
    @Query(value = """
        UPDATE AvailableSlotEntity s
        SET s.isReserved = false
        WHERE s.id = :slotId
        """)
    void markAvailable(@Param("slotId")  Long slotId);
}
