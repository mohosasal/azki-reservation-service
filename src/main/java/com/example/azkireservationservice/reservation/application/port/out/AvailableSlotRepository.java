package com.example.azkireservationservice.reservation.application.port.out;

import com.example.azkireservationservice.reservation.domain.model.Reservation;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AvailableSlotRepository {
    void markReserved(Long slotId);
    void markAvailable(Long slotId);
    Optional<AvailableSlotRepository> findNearestAvailableSlotForUpdate(LocalDateTime referenceTime);
}
