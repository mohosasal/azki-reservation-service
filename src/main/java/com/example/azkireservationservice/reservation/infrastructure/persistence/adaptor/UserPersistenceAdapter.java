package com.example.azkireservationservice.reservation.infrastructure.persistence.adaptor;

import com.example.azkireservationservice.reservation.application.port.out.UserRepository;
import com.example.azkireservationservice.reservation.infrastructure.persistence.mapper.SlotPersistenceMapper;
import com.example.azkireservationservice.reservation.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;


@Component
public class UserPersistenceAdapter implements UserRepository {

    private final UserJpaRepository userJpaRepository;


    public UserPersistenceAdapter(UserJpaRepository userJpaRepository) {
        this.userJpaRepository = userJpaRepository;
    }

    @Override
    @Cacheable(cacheNames = "existingUsers", key = "#userId", unless = "!#result")
    public boolean existsById(Long userId) {
        return userJpaRepository.existsById(userId);
    }
}
