package com.example.azkireservationservice.reservation.api;

import com.example.azkireservationservice.reservation.api.mapper.ReservationApiMapper;
import com.example.azkireservationservice.reservation.application.port.in.CancelReservationUseCase;
import com.example.azkireservationservice.reservation.application.port.in.ReserveSlotUseCase;
import com.example.azkireservationservice.reservation.domain.model.Reservation;
import com.example.azkireservationservice.reservation.domain.model.ReservationStatus;
import com.example.azkireservationservice.reservation.domain.model.exception.NoAvailableSlotException;
import com.example.azkireservationservice.reservation.domain.model.exception.ReservationNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
@Import(ReservationApiMapper.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ReserveSlotUseCase reserveSlotUseCase;

    @MockitoBean
    private CancelReservationUseCase cancelReservationUseCase;

    @Test
    void reserveSlot() throws Exception {
        LocalDateTime referenceTime = LocalDateTime.parse("2024-12-29T09:00:00");

        when(reserveSlotUseCase.reserveNearestSlot(1L, referenceTime))
            .thenReturn(new Reservation(
                10L,
                1L,
                2L,
                ReservationStatus.ACTIVE,
                LocalDateTime.parse("2024-12-29T09:01:00"),
                null
            ));

        mvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                              "userId": 1,
                              "referenceTime": "2024-12-29T09:00:00"
                            }
                            """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(10))
            .andExpect(jsonPath("$.slotId").value(2))
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void noSlotAvailable() throws Exception {
        LocalDateTime referenceTime = LocalDateTime.parse("2024-12-29T09:00:00");

        when(reserveSlotUseCase.reserveNearestSlot(1L, referenceTime))
            .thenThrow(new NoAvailableSlotException());

        mvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                              "userId": 1,
                              "referenceTime": "2024-12-29T09:00:00"
                            }
            """))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("NO_AVAILABLE_SLOT"))
            .andExpect(jsonPath("$.path").value("/api/reservations"))
            .andExpect(jsonPath("$.message").value("No slots available for the reservation"));
    }

    @Test
    void cancelReservation() throws Exception {
        mvc.perform(delete("/api/reservations/10"))
            .andExpect(status().isNoContent());
    }

    @Test
    void reservationNotFound() throws Exception {
        doThrow(new ReservationNotFoundException(10L))
            .when(cancelReservationUseCase)
            .cancelReservation(10L);

        mvc.perform(delete("/api/reservations/10"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("RESERVATION_NOT_FOUND"))
            .andExpect(jsonPath("$.path").value("/api/reservations/10"))
            .andExpect(jsonPath("$.message").value("Reservation with id 10 not found"));
    }

    @Test
    void invalidReserveRequest() throws Exception {
        mvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                {
                  "referenceTime": "2024-12-29T09:00:00"
                }
            """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.path").value("/api/reservations"))
            .andExpect(jsonPath("$.message").value("validation failed"))
            .andExpect(jsonPath("$.fields[0].field").value("userId"))
            .andExpect(jsonPath("$.fields[0].message").isNotEmpty());
    }

    @Test
    void malformedReserveRequest() throws Exception {
        mvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                {
                  "userId": 1,
                  "referenceTime": "not-a-date"
                }
                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"))
            .andExpect(jsonPath("$.path").value("/api/reservations"))
            .andExpect(jsonPath("$.message").value("Malformed request body"));
    }

}
