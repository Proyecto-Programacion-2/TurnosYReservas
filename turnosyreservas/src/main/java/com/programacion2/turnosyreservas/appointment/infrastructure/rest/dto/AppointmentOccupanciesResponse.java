package com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AppointmentOccupanciesResponse(
        long professionalId,
        LocalDate from,
        LocalDate to,
        List<OccupancyResponse> occupancies
) {
}
