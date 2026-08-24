package com.azki.reservation.domain.model.exception;

public class ReservationNotFoundException extends RuntimeException {
    public ReservationNotFoundException(Long reservationId) {
        super("Reservation with id " + reservationId + " not found");
    }
}
