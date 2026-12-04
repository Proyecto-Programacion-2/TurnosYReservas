package com.programacion2.turnosyreservas.appointment.infrastructure.rest.mapper;

import com.programacion2.turnosyreservas.appointment.application.exception.CatedraContractException;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentOccupancies;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.AppointmentOccupanciesResponse;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.OccupancyResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OccupanciesMapperTest {

    private OccupanciesMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new OccupanciesMapper();
    }

    @Test
    void mapsValidResponse() {
        LocalDate date = LocalDate.of(2026, 9, 14);
        Instant expiresAt = Instant.parse("2026-09-10T14:44:50Z");
        AppointmentOccupanciesResponse response = new AppointmentOccupanciesResponse(
                15,
                date,
                date,
                List.of(new OccupancyResponse(date, LocalTime.of(9, 30), "HELD", expiresAt))
        );

        AppointmentOccupancies result = mapper.toDomain(response);

        assertThat(result.professionalId()).isEqualTo(15);
        assertThat(result.occupancies()).hasSize(1);
        assertThat(result.occupancies().get(0).expiresAt()).isEqualTo(expiresAt);
    }

    @Test
    void rejectsUnknownStatus() {
        LocalDate date = LocalDate.of(2026, 9, 14);
        AppointmentOccupanciesResponse response = new AppointmentOccupanciesResponse(
                15,
                date,
                date,
                List.of(new OccupancyResponse(date, LocalTime.NOON, "UNKNOWN", null))
        );

        assertThatThrownBy(() -> mapper.toDomain(response))
                .isInstanceOf(CatedraContractException.class);
    }
}
