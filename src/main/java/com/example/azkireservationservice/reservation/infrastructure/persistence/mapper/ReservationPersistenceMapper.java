package com.example.azkireservationservice.reservation.infrastructure.persistence.mapper;

import com.example.azkireservationservice.reservation.domain.model.Reservation;
import com.example.azkireservationservice.reservation.domain.model.ReservationStatus;
import com.example.azkireservationservice.reservation.infrastructure.persistence.entity.ReservationEntity;
import org.springframework.stereotype.Component;

@Component
public class ReservationPersistenceMapper {

    public Reservation toDomain(ReservationEntity entity){
        return new Reservation(
            entity.getId(),
            entity.getUserId(),
            entity.getSlotId(),
            ReservationStatus.valueOf(entity.getReservationStatus().name()),
            entity.getCreatedAt(),
            entity.getCancelledAt()
        );
    }
}
