package com.example.azkireservationservice.reservation.api.dto;

import com.example.azkireservationservice.reservation.domain.model.Reservation;
import com.example.azkireservationservice.reservation.domain.model.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Reservation response.")
public record ReserveResponse(

    @Schema(example = "10")
    Long id,

    @Schema(example = "1")
    Long userId,

    @Schema(example = "2024-12-29T09:01:00")
    LocalDateTime createdAt,

    @Schema(nullable = true)
    LocalDateTime cancelledAt,

    @Schema(example = "2")
    Long slotId,

    @Schema(example = "ACTIVE")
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
