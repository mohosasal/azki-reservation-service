package com.example.azkireservationservice.reservation.infrastructure.persistence;

import com.example.azkireservationservice.reservation.domain.model.Reservation;
import com.example.azkireservationservice.reservation.domain.model.ReservationStatus;
import com.example.azkireservationservice.reservation.infrastructure.persistence.adaptor.ReservationPersistenceAdapter;
import com.example.azkireservationservice.reservation.utils.MySqlTestContainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ReservationPersistenceAdapterTest extends MySqlTestContainer {

    @Autowired
    private ReservationPersistenceAdapter adapter;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void cleanDb() {
        jdbc.update("DELETE FROM reservations");
        jdbc.update("DELETE FROM available_slots");
        jdbc.update("DELETE FROM users");

        jdbc.update("""
            INSERT INTO users (id, username, email, password)
            VALUES (1, 'user1', 'user1@example.com', 'password')
            """);

        jdbc.update("""
            INSERT INTO available_slots (id, start_time, end_time, is_reserved)
            VALUES (1, '2024-12-29 09:00:00', '2024-12-29 10:00:00', false)
            """);
    }

    @Test
    void savesActiveReservation() {
        Reservation reservation = adapter.saveActiveReservation(1L, 1L);

        assertThat(reservation.id()).isNotNull();
        assertThat(reservation.userId()).isEqualTo(1L);
        assertThat(reservation.slotId()).isEqualTo(1L);
        assertThat(reservation.status()).isEqualTo(ReservationStatus.ACTIVE);
        assertThat(reservation.createdAt()).isNotNull();
        assertThat(reservation.cancelledAt()).isNull();
    }

    @Test
    void findsOnlyActiveReservations() {
        Long id = adapter.saveActiveReservation(1L, 1L).id();

        assertThat(adapter.findActiveReservationById(id)).isPresent();

        adapter.cancelActiveReservation(id).orElseThrow();

        assertThat(adapter.findActiveReservationById(id)).isEmpty();
    }

    @Test
    void cancelsReservationWithoutDeletingIt() {
        Long id = adapter.saveActiveReservation(1L, 1L).id();

        Reservation cancelledReservation = adapter.cancelActiveReservation(id).orElseThrow();

        assertThat(cancelledReservation.status()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(cancelledReservation.cancelledAt()).isNotNull();

        String status = jdbc.queryForObject(
            "SELECT status FROM reservations WHERE id = ?",
            String.class,
            id
        );

        Object cancelledAt = jdbc.queryForObject(
            "SELECT cancelled_at FROM reservations WHERE id = ?",
            Object.class,
            id
        );

        assertThat(status).isEqualTo("CANCELLED");
        assertThat(cancelledAt).isNotNull();
    }
}
