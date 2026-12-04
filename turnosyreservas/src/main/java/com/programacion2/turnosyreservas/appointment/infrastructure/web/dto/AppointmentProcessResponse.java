package com.programacion2.turnosyreservas.appointment.infrastructure.web.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentProcessResponse(
        Long id,
        Long professionalId,
        LocalDate appointmentDate,
        LocalTime startTime,
        LocalTime endTime,
        String holdId,
        String reservationProcessId,
        Long reservationId,
        String status,
        Instant expiresAt,
        String patientFirstName,
        String patientLastName,
        String patientPhone,
        String lastReason,
        Instant createdAt,
        Instant updatedAt
) {}
