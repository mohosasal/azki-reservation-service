package com.azki.reservation.application.port.in;

import com.azki.reservation.domain.model.Reservation;

import java.time.LocalDateTime;

public interface ReserveSlotUseCase {
    Reservation reserveNearestSlot(Long userId, LocalDateTime referenceTime);
}
