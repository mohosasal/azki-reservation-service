package com.example.azkireservationservice.reservation.infrastructure.persistence.entity;

import com.example.azkireservationservice.reservation.domain.model.ReservationStatus;
import jakarta.persistence.*;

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
    private ReservationStatusEntity reservationStatus;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    protected ReservationEntity() {}
    public ReservationEntity(Long userId, Long slotId, ReservationStatusEntity reservationStatus){
        this.userId = userId;
        this.slotId = slotId;
        this.reservationStatus = reservationStatus;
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
        return reservationStatus;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }
    public void cancel(LocalDateTime cancelledAt) {
        this.reservationStatus = ReservationStatusEntity.CANCELLED;
        this.cancelledAt = cancelledAt;
    }


}
