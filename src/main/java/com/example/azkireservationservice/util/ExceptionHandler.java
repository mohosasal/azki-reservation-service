package com.example.azkireservationservice.util;

import com.example.azkireservationservice.reservation.api.dto.ApiErrorCode;
import com.example.azkireservationservice.reservation.api.dto.ErrorResponse;
import com.example.azkireservationservice.reservation.domain.model.exception.NoAvailableSlotException;
import com.example.azkireservationservice.reservation.domain.model.exception.ReservationNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import com.example.azkireservationservice.reservation.domain.model.exception.UserNotFoundException;

import java.util.List;

@RestControllerAdvice
public class ExceptionHandler {


    @org.springframework.web.bind.annotation.ExceptionHandler(NoAvailableSlotException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErrorResponse> handleNotAvailableSlot (
        NoAvailableSlotException exception,
        HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.of(
                ApiErrorCode.NO_AVAILABLE_SLOT,
                exception.getMessage(),
                request.getRequestURI()
            ));
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(ReservationNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErrorResponse> handleReservationNotFound (
        ReservationNotFoundException exception,
        HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.of(
                ApiErrorCode.RESERVATION_NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI()
            ));
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleValidation(
        MethodArgumentNotValidException exception,
        HttpServletRequest request)
    {
        List<ErrorResponse.FieldError> fields = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(error -> new ErrorResponse.FieldError(
                error.getField(),
                error.getDefaultMessage()
            ))
            .toList();

        return ResponseEntity.badRequest()
            .body(ErrorResponse.withFields(
                ApiErrorCode.VALIDATION_ERROR,
                "validation failed",
                request.getRequestURI(),
                fields
            ));
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErrorResponse> handleUserNotFound(
        UserNotFoundException exception,
        HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.of(
                ApiErrorCode.USER_NOT_FOUND,
                exception.getMessage(),
                request.getRequestURI()
            ));
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
        Exception exception,
        HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse.of(
                ApiErrorCode.INTERNAL_SERVER_ERROR,
                "unxpected server error",
                request.getRequestURI()
            ));
    }

}
