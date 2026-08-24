package com.example.azkireservationservice.reservation.api;

import com.example.azkireservationservice.reservation.api.dto.ReserveRequest;
import com.example.azkireservationservice.reservation.api.dto.ReserveResponse;
import com.example.azkireservationservice.reservation.api.mapper.ReservationApiMapper;
import com.example.azkireservationservice.reservation.application.port.in.CancelReservationUseCase;
import com.example.azkireservationservice.reservation.application.port.in.ReserveSlotUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.example.azkireservationservice.reservation.api.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "Reservation command APIs")
public class ReservationController {

    private final ReserveSlotUseCase reservationUseCase;
    private final CancelReservationUseCase cancelReservationUseCase;
    private final ReservationApiMapper mapper;

    public ReservationController(
        ReserveSlotUseCase reservationUseCase,
        CancelReservationUseCase cancelReservationUseCase,
        ReservationApiMapper mapper
    ) {
        this.reservationUseCase = reservationUseCase;
        this.cancelReservationUseCase = cancelReservationUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)

    @Operation(
        summary = "Reserve nearest available slot",
        description = "Finds the nearest available slot from the given reference time and reserves it atomically."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Reservation created",
            content = @Content(schema = @Schema(implementation = ReserveResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "No available slot found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })

    public ReserveResponse reserve(@Valid @RequestBody ReserveRequest request) {
        return mapper.toReservationResponse(
            reservationUseCase.reserveNearestSlot(request.userId(), request.referenceTime())
        );
    }

    @DeleteMapping("/{reserveId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)

    @Operation(
        summary = "Cancel reservation",
        description = "Cancels an active reservation and makes its slot available again."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Reservation cancelled"),
        @ApiResponse(
            responseCode = "404",
            description = "Reservation not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })

    public void cancel(@PathVariable Long reserveId) {
        cancelReservationUseCase.cancelReservation(reserveId);
    }
}
