package com.example.azkireservationservice.reservation.infrastructure.persistence;

import com.example.azkireservationservice.reservation.domain.model.AvailableSlot;
import com.example.azkireservationservice.reservation.infrastructure.persistence.adaptor.SlotPersistenceAdapter;
import com.example.azkireservationservice.reservation.utils.MySqlTestContainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class SlotPersistenceAdapterTest extends MySqlTestContainer {

    @Autowired
    private SlotPersistenceAdapter adapter;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void cleanDb() {
        jdbc.update("DELETE FROM reservations");
        jdbc.update("DELETE FROM available_slots");

        jdbc.update("""
            INSERT INTO available_slots (id, start_time, end_time, is_reserved)
            VALUES
              (1, '2024-12-29 09:00:00', '2024-12-29 10:00:00', false),
              (2, '2024-12-29 10:00:00', '2024-12-29 11:00:00', false),
              (3, '2024-12-29 11:00:00', '2024-12-29 12:00:00', true)
            """);
    }

    @Test
    void findsNearestAvailableSlot() {
        AvailableSlot slot = adapter.findNearestAvailableSlotForUpdate(
            LocalDateTime.parse("2024-12-29T09:30:00")
        ).orElseThrow();

        assertThat(slot.id()).isEqualTo(2L);
    }

    @Test
    void doesNotReturnReservedSlots() {
        assertThat(adapter.findNearestAvailableSlotForUpdate(
            LocalDateTime.parse("2024-12-29T10:30:00")
        )).isEmpty();
    }

    @Test
    void updatesSlotState() {
        adapter.markReserved(1L);
        assertThat(isReserved(1L)).isTrue();

        adapter.markAvailable(1L);
        assertThat(isReserved(1L)).isFalse();
    }

    private Boolean isReserved(Long slotId) {
        return jdbc.queryForObject(
            "SELECT is_reserved FROM available_slots WHERE id = ?",
            Boolean.class,
            slotId
        );
    }
}
