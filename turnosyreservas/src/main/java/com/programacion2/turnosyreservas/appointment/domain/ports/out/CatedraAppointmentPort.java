package com.programacion2.turnosyreservas.appointment.domain.ports.out;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public interface CatedraAppointmentPort {

    HoldResult createHold(long professionalId, LocalDate date, LocalTime startTime, String externalPatientId);

    ConfirmResult confirmHold(String holdId, String externalPatientId, String patientFirstName, String patientLastName);

    CancelResult cancel(String reservationProcessId, String reason);

    record HoldResult(String holdId, String reservationProcessId, String status, Instant expiresAt) {}

    record ConfirmResult(String reservationProcessId, String status, Instant expiresAt) {}

    record CancelResult(Long reservationId, String reservationProcessId, String status, Instant cancelledAt) {}
}
