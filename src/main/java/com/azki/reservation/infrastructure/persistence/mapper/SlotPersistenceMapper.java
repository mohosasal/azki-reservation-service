package com.azki.reservation.infrastructure.persistence.mapper;

import com.azki.reservation.domain.model.AvailableSlot;
import com.azki.reservation.infrastructure.persistence.entity.AvailableSlotEntity;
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
