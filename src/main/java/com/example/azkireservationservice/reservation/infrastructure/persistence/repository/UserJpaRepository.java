package com.example.azkireservationservice.reservation.infrastructure.persistence.repository;

import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {
}
