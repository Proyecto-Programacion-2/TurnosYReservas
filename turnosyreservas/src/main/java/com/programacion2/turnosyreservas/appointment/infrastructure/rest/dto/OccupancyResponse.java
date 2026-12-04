package com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OccupancyResponse(
        LocalDate date,
        LocalTime startTime,
        String status,
        Instant expiresAt
) {
}
