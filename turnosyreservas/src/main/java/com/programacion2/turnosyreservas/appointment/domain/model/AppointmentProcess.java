package com.programacion2.turnosyreservas.appointment.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentProcess(
        Long id,
        Long userId,
        String externalPatientId,
        long professionalId,
        LocalDate appointmentDate,
        LocalTime startTime,
        LocalTime endTime,
        String holdId,
        String reservationProcessId,
        Long reservationId,
        AppointmentProcessStatus status,
        Instant expiresAt,
        String patientFirstName,
        String patientLastName,
        String patientPhone,
        String lastRequestEventId,
        String lastReason,
        Instant createdAt,
        Instant updatedAt
) {
    public boolean isFinal() {
        return status == AppointmentProcessStatus.CONFIRMED
                || status == AppointmentProcessStatus.CANCELLED
                || status == AppointmentProcessStatus.EXPIRED
                || status == AppointmentProcessStatus.INVALID
                || status == AppointmentProcessStatus.FAILED;
    }

    public boolean ownedBy(Long currentUserId) {
        return currentUserId != null && currentUserId.equals(userId);
    }
}
