package com.example.azkireservationservice.reservation.application.port.out;

public interface UserRepository {
        boolean existsById(Long userId);
}

