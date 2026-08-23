package com.example.azkireservationservice.reservation.infrastructure.persistence.mapper;

import com.example.azkireservationservice.reservation.domain.model.AvailableSlot;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.AvailableSlotEntity;
import org.springframework.stereotype.Component;

@Component
public class SlotPersistenceMapper {

    public AvailableSlot toDomain(AvailableSlotEntity entity) {
        return new AvailableSlot(
            entity.getId(),
            entity.getStartTime(),
            entity.getEndTime(),
            entity.isReserved()
        );
    }
}
