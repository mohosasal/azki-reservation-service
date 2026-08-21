package com.example.azkireservationservice.reservation.domain.model;

import java.time.LocalDateTime;

public record Reservation(
    Long id,
    Long userId,
    Long slotId,
    ReservationStatus status,
    LocalDateTime createdAt,
    LocalDateTime cancelledAt
) {
    public boolean isCancelled() {
        return status == ReservationStatus.CANCELLED;
    }
    public boolean isActive() {
        return status == ReservationStatus.ACTIVE;
    }
}
