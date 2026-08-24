package com.example.azkireservationservice.reservation.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Request body for reserving the nearest available slot.")
public record ReserveRequest(

    @NotNull
    @Schema(description = "User id requesting the reservation.", example = "1")
    Long userId,

    @NotNull
    @Schema(description = "Reference time used to find the nearest available slot.", example = "2024-12-29T09:00:00")
    LocalDateTime referenceTime
    ) {
}
