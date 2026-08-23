package com.example.azkireservationservice.reservation.api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ReserveRequest(
    @NotNull Long userId,
    @NotNull LocalDateTime referenceTime
    ) {
}
