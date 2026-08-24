package com.example.azkireservationservice.reservation.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.List;


@Schema(description = "Error response.")
public record ErrorResponse(

    String code,
    String path,


    @Schema(example = "No available slot found")
    String message,

    OffsetDateTime timestamp,
    List<FieldError> fields

) {
    public static ErrorResponse of(ApiErrorCode code, String message, String path) {
        return new ErrorResponse(code.name(), path, message, OffsetDateTime.now(), List.of());
    }

    public static ErrorResponse withFields(
        ApiErrorCode code,
        String message,
        String path,
        List<FieldError> fields
    ) {
        return new ErrorResponse(code.name(), path, message, OffsetDateTime.now(), fields);
    }

    public record FieldError(
        String field,
        String message
    ) {
    }
}
