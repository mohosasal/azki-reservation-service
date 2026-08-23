package com.example.azkireservationservice.reservation.infrastructure.persistence.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;
    private String email;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", insertable = false, updatable = false)    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }
}
