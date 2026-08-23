package com.example.azkireservationservice.reservation.api.mapper;

import com.example.azkireservationservice.reservation.api.dto.ReserveResponse;
import com.example.azkireservationservice.reservation.domain.model.Reservation;
import org.springframework.stereotype.Component;

@Component
public class ReservationApiMapper {

    public ReserveResponse toReservationResponse(Reservation reservation) {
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
