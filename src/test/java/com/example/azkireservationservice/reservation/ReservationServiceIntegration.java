package com.example.azkireservationservice.reservation;

import com.example.azkireservationservice.reservation.application.port.in.CancelReservationUseCase;
import com.example.azkireservationservice.reservation.application.port.in.ReserveSlotUseCase;
import com.example.azkireservationservice.reservation.application.port.out.ReservationRepository;
import com.example.azkireservationservice.reservation.infrastructure.persistence.repository.AvailableSlotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@SpringBootTest
public class ReservationServiceIntegration {

    @Autowired
    private AvailableSlotRepository availableSlotRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ReserveSlotUseCase reserveSlotUseCase;

    @Autowired
    private CancelReservationUseCase cancelReservationUseCase2;
}
