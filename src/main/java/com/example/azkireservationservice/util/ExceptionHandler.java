package com.example.azkireservationservice.util;

import com.example.azkireservationservice.reservation.api.dto.ApiErrorCode;
import com.example.azkireservationservice.reservation.api.dto.ErrorResponse;
import com.example.azkireservationservice.reservation.domain.model.exception.NoAvailableSlotException;
import com.example.azkireservationservice.reservation.domain.model.exception.ReservationNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.example.azkireservationservice.reservation.domain.model.exception.UserNotFoundException;

import java.util.List;

@RestControllerAdvice
public class ExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ExceptionHandler.class);

    @org.springframework.web.bind.annotation.ExceptionHandler(NoAvailableSlotException.class)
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

    @org.springframework.web.bind.annotation.ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMalformedRequest(
        HttpMessageNotReadableException exception,
        HttpServletRequest request
    ) {
        return ResponseEntity.badRequest()
            .body(ErrorResponse.of(
                ApiErrorCode.MALFORMED_REQUEST,
                "Malformed request body",
                request.getRequestURI()
            ));
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(UserNotFoundException.class)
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
        log.error("Unexpected error while handling request {}", request.getRequestURI(), exception);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse.of(
                ApiErrorCode.INTERNAL_SERVER_ERROR,
                "Unexpected server error",
                request.getRequestURI()
            ));
    }

}
