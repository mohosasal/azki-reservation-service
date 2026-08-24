package com.azki.reservation.application.port.out;

public interface UserRepository {
        boolean existsById(Long userId);
}

