CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(255) NOT NULL,
                       email VARCHAR(255) NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

                       CONSTRAINT uq_users_username UNIQUE (username),
                       CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE TABLE available_slots (
                                 id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 start_time DATETIME(6) NOT NULL,
                                 end_time DATETIME(6) NOT NULL,
                                 is_reserved BOOLEAN NOT NULL DEFAULT FALSE,

                                 CONSTRAINT chk_available_slots_time_range
                                     CHECK (end_time > start_time),

                                 CONSTRAINT uq_available_slots_time_range
                                     UNIQUE (start_time, end_time)
);

CREATE TABLE reservations (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              user_id BIGINT NOT NULL,
                              slot_id BIGINT NOT NULL,
                              status VARCHAR(20) NOT NULL,
                              cancelled_at DATETIME(6) NULL,
                              created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

                              active_slot_id BIGINT GENERATED ALWAYS AS (
                                  CASE
                                      WHEN status = 'ACTIVE' THEN slot_id
                                      ELSE NULL
                                      END
                                  ) STORED,

                              CONSTRAINT chk_reservations_status
                                  CHECK (status IN ('ACTIVE', 'CANCELLED')),

                              CONSTRAINT chk_reservations_cancelled_at
                                  CHECK (
                                      (status = 'ACTIVE' AND cancelled_at IS NULL)
                                          OR
                                      (status = 'CANCELLED' AND cancelled_at IS NOT NULL)
                                      ),

                              CONSTRAINT fk_reservations_user
                                  FOREIGN KEY (user_id) REFERENCES users(id),

                              CONSTRAINT fk_reservations_slot
                                  FOREIGN KEY (slot_id) REFERENCES available_slots(id),

                              CONSTRAINT uq_reservations_active_slot
                                  UNIQUE (active_slot_id)
);

CREATE INDEX idx_available_slots_nearest
    ON available_slots (is_reserved, start_time, id);

CREATE INDEX idx_reservations_user
    ON reservations (user_id);

CREATE INDEX idx_reservations_slot
    ON reservations (slot_id);
