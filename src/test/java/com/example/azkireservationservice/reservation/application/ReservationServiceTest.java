package com.example.azkireservationservice.reservation.application;

import com.example.azkireservationservice.reservation.application.port.out.AvailableSlotRepository;
import com.example.azkireservationservice.reservation.application.port.out.ReservationRepository;
import com.example.azkireservationservice.reservation.application.port.out.UserRepository;
import com.example.azkireservationservice.reservation.application.service.ReservationService;
import com.example.azkireservationservice.reservation.domain.model.AvailableSlot;
import com.example.azkireservationservice.reservation.domain.model.Reservation;
import com.example.azkireservationservice.reservation.domain.model.ReservationStatus;
import com.example.azkireservationservice.reservation.domain.model.exception.NoAvailableSlotException;
import com.example.azkireservationservice.reservation.domain.model.exception.ReservationNotFoundException;
import com.example.azkireservationservice.reservation.domain.model.exception.UserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ReservationServiceTest {

    private AvailableSlotRepository slotRepository;
    private ReservationRepository reservationRepository;
    private ReservationService service;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        slotRepository = mock(AvailableSlotRepository.class);
        reservationRepository = mock(ReservationRepository.class);
        userRepository = mock(UserRepository.class);
        service = new ReservationService(reservationRepository, slotRepository, userRepository);
    }

    @Test
    void reserveNearestSlot() {
        LocalDateTime referenceTime = LocalDateTime.parse("2024-12-29T09:00:00");
        when(userRepository.existsById(1L)).thenReturn(true);
        AvailableSlot slot = slot(1L);

        when(slotRepository.findNearestAvailableSlotForUpdate(referenceTime))
            .thenReturn(Optional.of(slot));

        when(reservationRepository.saveActiveReservation(1L, 1L))
            .thenReturn(activeReservation(10L, 1L, 1L));

        Reservation reservation = service.reserveNearestSlot(1L, referenceTime);

        assertThat(reservation.id()).isEqualTo(10L);
        assertThat(reservation.userId()).isEqualTo(1L);
        assertThat(reservation.slotId()).isEqualTo(1L);
        assertThat(reservation.status()).isEqualTo(ReservationStatus.ACTIVE);

        verify(slotRepository).markReserved(1L);
        verify(reservationRepository).saveActiveReservation(1L, 1L);
    }

    @Test
    void reserveFailsWhenNoSlotIsAvailable() {
        LocalDateTime referenceTime = LocalDateTime.parse("2024-12-29T09:00:00");
        when(userRepository.existsById(1L)).thenReturn(true);

        when(slotRepository.findNearestAvailableSlotForUpdate(referenceTime))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reserveNearestSlot(1L, referenceTime))
            .isInstanceOf(NoAvailableSlotException.class);

        verify(slotRepository, never()).markReserved(anyLong());
        verify(reservationRepository, never()).saveActiveReservation(anyLong(), anyLong());
    }

    @Test
    void cancelReservation() {
        Reservation reservation = activeReservation(10L, 1L, 3L);

        when(reservationRepository.findActiveReservationByIdForUpdate(10L))
            .thenReturn(Optional.of(reservation));

        service.cancelReservation(10L);

        verify(reservationRepository).cancelReservation(10L);
        verify(slotRepository).markAvailable(3L);
    }

    @Test
    void cancelFailsWhenReservationDoesNotExist() {
        when(reservationRepository.findActiveReservationByIdForUpdate(10L))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancelReservation(10L))
            .isInstanceOf(ReservationNotFoundException.class);

        verify(reservationRepository, never()).cancelReservation(anyLong());
        verify(slotRepository, never()).markAvailable(anyLong());
    }

    @Test
    void reserveFailsWhenUserDoesNotExist() {
        LocalDateTime referenceTime = LocalDateTime.parse("2024-12-29T09:00:00");

        when(userRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.reserveNearestSlot(1L, referenceTime))
            .isInstanceOf(UserNotFoundException.class);

        verify(slotRepository, never()).findNearestAvailableSlotForUpdate(any());
        verify(slotRepository, never()).markReserved(anyLong());
        verify(reservationRepository, never()).saveActiveReservation(anyLong(), anyLong());
    }


    private AvailableSlot slot(Long id) {
        return new AvailableSlot(
            id,
            LocalDateTime.parse("2024-12-29T09:00:00"),
            LocalDateTime.parse("2024-12-29T10:00:00"),
            false
        );
    }

    private Reservation activeReservation(Long id, Long userId, Long slotId) {
        return new Reservation(
            id,
            userId,
            slotId,
            ReservationStatus.ACTIVE,
            LocalDateTime.parse("2024-12-29T09:05:00"),
            null
        );
    }
}
