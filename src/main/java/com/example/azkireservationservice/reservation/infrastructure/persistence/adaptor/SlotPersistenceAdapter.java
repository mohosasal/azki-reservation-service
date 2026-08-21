package com.example.azkireservationservice.reservation.infrastructure.persistence.adaptor;

import com.example.azkireservationservice.reservation.application.port.out.AvailableSlotRepository;
import com.example.azkireservationservice.reservation.domain.model.Reservation;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class SlotPersistenceAdapter implements AvailableSlotRepository {
    @Override
    public void markReserved(Long slotId) {

    }

    @Override
    public void markAvailable(Long slotId) {

    }

    @Override
    public Optional<Reservation> findNearestAvailableSlotForUpdate(LocalDateTime referenceTime) {
        return Optional.empty();
    }
}
