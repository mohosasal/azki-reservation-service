package com.example.azkireservationservice.reservation.api.dto;

import com.example.azkireservationservice.reservation.domain.model.Reservation;
import com.example.azkireservationservice.reservation.domain.model.ReservationStatus;

import java.time.LocalDateTime;

public record ReserveResponse(
    Long id,
    Long userId,
    LocalDateTime createdAt,
    LocalDateTime cancelledAt,
    Long slotId,
    ReservationStatus status
) {
    public static ReserveResponse from(Reservation reservation) {
        return new ReserveResponse(
            reservation.id(),
            reservation.userId(),
            reservation.createdAt(),
            reservation.cancelledAt(),
            reservation.slotId(),
            reservation.status()
        );
    }
}
