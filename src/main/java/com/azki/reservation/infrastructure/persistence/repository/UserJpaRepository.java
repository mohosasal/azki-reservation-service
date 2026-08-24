package com.azki.reservation.infrastructure.persistence.repository;

import com.azki.reservation.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {
}
