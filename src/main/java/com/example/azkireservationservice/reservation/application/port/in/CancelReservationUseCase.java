package com.example.azkireservationservice.reservation.application.port.in;

public interface CancelReservationUseCase {
    //todo should consider userId ?
    void cancelReservation(Long reservationId);
}
