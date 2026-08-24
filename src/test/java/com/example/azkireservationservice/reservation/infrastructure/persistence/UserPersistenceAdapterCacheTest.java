package com.example.azkireservationservice.reservation.infrastructure.persistence;

import com.example.azkireservationservice.config.CacheConfig;
import com.example.azkireservationservice.reservation.application.port.out.UserRepository;
import com.example.azkireservationservice.reservation.infrastructure.persistence.adaptor.UserPersistenceAdapter;
import com.example.azkireservationservice.reservation.infrastructure.persistence.repository.UserJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(classes = {CacheConfig.class, UserPersistenceAdapter.class})
class UserPersistenceAdapterCacheTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private UserJpaRepository userJpaRepository;

    @BeforeEach
    void clearCache() {
        cacheManager.getCache("existingUsers").clear();
    }

    @Test
    void cachesExistingUsersButNotMissingUsers() {
        when(userJpaRepository.existsById(1L)).thenReturn(true);
        when(userJpaRepository.existsById(99L)).thenReturn(false);

        assertThat(userRepository.existsById(1L)).isTrue();
        assertThat(userRepository.existsById(1L)).isTrue();
        assertThat(userRepository.existsById(99L)).isFalse();
        assertThat(userRepository.existsById(99L)).isFalse();

        verify(userJpaRepository, times(1)).existsById(1L);
        verify(userJpaRepository, times(2)).existsById(99L);
    }
}
