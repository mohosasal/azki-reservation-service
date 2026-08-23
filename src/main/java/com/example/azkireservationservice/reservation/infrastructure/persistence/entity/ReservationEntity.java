package com.example.azkireservationservice.reservation.infrastructure.persistence.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class ReservationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "slot_id")
    private Long slotId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ReservationStatusEntity status;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", insertable = false, updatable = false)    private LocalDateTime createdAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    protected ReservationEntity() {}
    public ReservationEntity(Long userId, Long slotId, ReservationStatusEntity reservationStatus){
        this.userId = userId;
        this.slotId = slotId;
        this.status = reservationStatus;
    }
    public Long getId() {
        return id;
    }
    public Long getUserId() {
        return userId;
    }
    public Long getSlotId() {
        return slotId;
    }
    public ReservationStatusEntity getReservationStatus() {
        return status;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }
    public void cancel(LocalDateTime cancelledAt) {
        this.status = ReservationStatusEntity.CANCELLED;
        this.cancelledAt = cancelledAt;
    }


}
