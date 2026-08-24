package com.example.azkireservationservice.reservation.domain.model.exception;

public class UserNotFoundException extends RuntimeException{
    public UserNotFoundException(Long userId) {
        super("Could not find user with id: " + userId);
    }
}
