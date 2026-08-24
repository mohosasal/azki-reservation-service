package com.example.azkireservationservice.reservation.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;


@Schema(description = "Error response.")
public record ErrorResponse(

    @Schema(example = "No available slot found")
    String message,

    LocalDateTime timestamp
) {
    public static ErrorResponse of(String message) {
        return new ErrorResponse(message, LocalDateTime.now());
    }
}
