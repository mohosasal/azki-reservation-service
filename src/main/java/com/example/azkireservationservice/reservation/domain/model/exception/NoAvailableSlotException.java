package com.example.azkireservationservice.reservation.domain.model.exception;

public class NoAvailableSlotException extends RuntimeException {
    public NoAvailableSlotException() {
        super("No slots available for the reservation");
    }
}
