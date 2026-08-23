package com.example.azkireservationservice.reservation.api;

import com.example.azkireservationservice.reservation.api.dto.ReserveRequest;
import com.example.azkireservationservice.reservation.api.dto.ReserveResponse;
import com.example.azkireservationservice.reservation.api.mapper.ReservationApiMapper;
import com.example.azkireservationservice.reservation.application.port.in.CancelReservationUseCase;
import com.example.azkireservationservice.reservation.application.port.in.ReserveSlotUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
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
    public ReserveResponse reserve(@Valid @RequestBody ReserveRequest request) {
        return mapper.toReservationResponse(
            reservationUseCase.reserveNearestSlot(request.userId(), request.referenceTime())
        );
    }

    @DeleteMapping("/{reserveId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long reserveId) {
        cancelReservationUseCase.cancelReservation(reserveId);
    }
}
