package com.example.azkireservationservice.reservation;

import com.example.azkireservationservice.reservation.application.port.in.ReserveSlotUseCase;
import com.example.azkireservationservice.reservation.domain.model.Reservation;
import com.example.azkireservationservice.reservation.utils.MySqlTestContainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ReservationServiceIntegrationTest extends MySqlTestContainer {

    private static final LocalDateTime REFERENCE_TIME =
        LocalDateTime.parse("2024-12-29T09:00:00");

    @Autowired
    private ReserveSlotUseCase reserveSlotUseCase;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM reservations");
        jdbc.update("DELETE FROM available_slots");
        jdbc.update("DELETE FROM users");

        jdbc.update("""
            INSERT INTO users (id, username, email, password)
            VALUES
              (1, 'user1', 'user1@example.com', 'password'),
              (2, 'user2', 'user2@example.com', 'password'),
              (3, 'user3', 'user3@example.com', 'password'),
              (4, 'user4', 'user4@example.com', 'password'),
              (5, 'user5', 'user5@example.com', 'password')
            """);

        jdbc.update("""
            INSERT INTO available_slots (id, start_time, end_time, is_reserved)
            VALUES
              (1, '2024-12-29 09:00:00', '2024-12-29 10:00:00', false),
              (2, '2024-12-29 10:00:00', '2024-12-29 11:00:00', false),
              (3, '2024-12-29 11:00:00', '2024-12-29 12:00:00', false),
              (4, '2024-12-29 12:00:00', '2024-12-29 13:00:00', false),
              (5, '2024-12-29 13:00:00', '2024-12-29 14:00:00', false)
            """);
    }

    @Test
    void reservesDifferentSlotsUnderConcurrentRequests() throws Exception {
        int requestCount = 5;

        CountDownLatch ready = new CountDownLatch(requestCount);
        CountDownLatch start = new CountDownLatch(1);

        var executor = Executors.newFixedThreadPool(requestCount);

        try {
            List<Future<Reservation>> futures = new ArrayList<>();

            for (long userId = 1; userId <= requestCount; userId++) {
                futures.add(executor.submit(reserveAfterStartSignal(userId, ready, start)));
            }

            assertThat(ready.await(2, TimeUnit.SECONDS)).isTrue();

            start.countDown();

            List<Long> reservedSlotIds = new ArrayList<>();
            for (Future<Reservation> future : futures) {
                reservedSlotIds.add(future.get(5, TimeUnit.SECONDS).slotId());
            }

            assertThat(reservedSlotIds)
                .hasSize(requestCount)
                .doesNotHaveDuplicates();
        } finally {
            executor.shutdownNow();
        }
    }

    private Callable<Reservation> reserveAfterStartSignal(
        Long userId,
        CountDownLatch ready,
        CountDownLatch start
    ) {
        return () -> {
            ready.countDown();
            start.await();

            return reserveSlotUseCase.reserveNearestSlot(userId, REFERENCE_TIME);
        };
    }
}
