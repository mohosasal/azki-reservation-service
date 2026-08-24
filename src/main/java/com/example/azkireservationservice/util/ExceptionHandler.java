package com.example.azkireservationservice.util;

import com.example.azkireservationservice.reservation.api.dto.ErrorResponse;
import com.example.azkireservationservice.reservation.domain.model.exception.NoAvailableSlotException;
import com.example.azkireservationservice.reservation.domain.model.exception.ReservationNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import com.example.azkireservationservice.reservation.domain.model.exception.UserNotFoundException;

@RestControllerAdvice
public class ExceptionHandler {

    @org.springframework.web.bind.annotation.ExceptionHandler(NoAvailableSlotException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotAvailableSlot (NoAvailableSlotException exception) {
        return ErrorResponse.of(exception.getMessage());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(ReservationNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleReservationNotFound (ReservationNotFoundException exception) {
        return ErrorResponse.of(exception.getMessage());
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(MethodArgumentNotValidException exception) {
        return ErrorResponse.of("Invalid request");
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleUserNotFound(UserNotFoundException exception) {
        return ErrorResponse.of(exception.getMessage());
    }


}
