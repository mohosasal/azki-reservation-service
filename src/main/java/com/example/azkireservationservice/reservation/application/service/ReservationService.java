package com.example.azkireservationservice.reservation.application.service;

import com.example.azkireservationservice.reservation.application.port.in.CancelReservationUseCase;
import com.example.azkireservationservice.reservation.application.port.in.ReserveSlotUseCase;
import com.example.azkireservationservice.reservation.application.port.out.AvailableSlotRepository;
import com.example.azkireservationservice.reservation.application.port.out.ReservationRepository;
import com.example.azkireservationservice.reservation.domain.model.AvailableSlot;
import com.example.azkireservationservice.reservation.domain.model.Reservation;
import com.example.azkireservationservice.reservation.domain.model.exception.NoAvailableSlotException;
import com.example.azkireservationservice.reservation.domain.model.exception.ReservationNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReservationService implements ReserveSlotUseCase, CancelReservationUseCase {

    private final ReservationRepository reservationRepository;
    private final AvailableSlotRepository  availableSlotRepository;

    public ReservationService(ReservationRepository reservationRepository, AvailableSlotRepository availableSlotRepository) {
        this.reservationRepository = reservationRepository;
        this.availableSlotRepository = availableSlotRepository;
    }

    @Override
    @Transactional
    public Reservation reserveNearestSlot(Long userId, LocalDateTime referenceTime) {
        AvailableSlot slotToBeReserved = availableSlotRepository
            .findNearestAvailableSlotForUpdate(referenceTime)
            .orElseThrow(NoAvailableSlotException::new);
        availableSlotRepository.markReserved(slotToBeReserved.id());
        return reservationRepository.saveActiveReservation(userId, slotToBeReserved.id());
    }

    @Override
    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservationToBeCancelled = reservationRepository
            .findActiveReservationById(reservationId)
            .orElseThrow(
                () -> new ReservationNotFoundException(reservationId)
            );
        reservationRepository.cancelReservation(reservationId);
        availableSlotRepository.markAvailable(reservationToBeCancelled.slotId());
    }
}
