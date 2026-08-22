package com.example.azkireservationservice.reservation.infrastructure.persistence.adaptor;

import com.example.azkireservationservice.reservation.application.port.out.AvailableSlotRepository;
import com.example.azkireservationservice.reservation.domain.model.AvailableSlot;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class SlotPersistenceAdapter implements AvailableSlotRepository {
    private final com.example.azkireservationservice.reservation.infrastructure.persistence.repository.AvailableSlotRepository availableSlotRepository;

    public SlotPersistenceAdapter(com.example.azkireservationservice.reservation.infrastructure.persistence.repository.AvailableSlotRepository availableSlotRepository) {
        this.availableSlotRepository = availableSlotRepository;
    }

    @Override
    public void markReserved(Long slotId) {
        availableSlotRepository.markReserved(slotId);
    }

    @Override
    public void markAvailable(Long slotId) {
        availableSlotRepository.markAvailable(slotId);
    }

    @Override
    public Optional<AvailableSlot> findNearestAvailableSlotForUpdate(LocalDateTime referenceTime) {
        return availableSlotRepository
            .findNearestAvailableSlotForUpdate(referenceTime)
            .map(slot -> new AvailableSlot(
                slot.getId(),
                slot.getStartTime(),
                slot.getEndTime(),
                slot.isReserved()
            ));
    }
}
