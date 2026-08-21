package com.example.azkireservationservice.reservation.domain.model;

import java.time.LocalDateTime;

public record AvailableSlot(
    Long id,
    LocalDateTime startTime,
    LocalDateTime endTime,
    boolean reserved
) {
}
