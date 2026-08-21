package com.example.azkireservationservice.reservation.application.port.in;

import com.example.azkireservationservice.reservation.domain.model.Reservation;

import java.time.LocalDateTime;

public interface ReserveSlotUseCase {
    Reservation reserveNearestSlot(Long userId, LocalDateTime referenceTime);
}
