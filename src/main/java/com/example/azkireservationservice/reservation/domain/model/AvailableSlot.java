package com.example.azkireservationservice.reservation.domain.model;

import java.time.LocalDateTime;

public record AvailableSlot(
    Long id,
    LocalDateTime startTime,
    LocalDateTime endTime,
    boolean reserved
) {
    public boolean isAvailable() {
        return !reserved;
    }
    public AvailableSlot {
        if(!endTime.isAfter(startTime)){
            throw new IllegalArgumentException("slot start time must be before end time");
        }
    }
}
