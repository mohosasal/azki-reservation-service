package com.azki.reservation.application.port.in;

public interface CancelReservationUseCase {
    //todo should consider userId ?
    void cancelReservation(Long reservationId);
}
