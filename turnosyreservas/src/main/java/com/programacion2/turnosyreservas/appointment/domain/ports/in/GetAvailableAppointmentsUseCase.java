package com.programacion2.turnosyreservas.appointment.domain.ports.in;

import com.programacion2.turnosyreservas.appointment.domain.model.AvailabilityResult;

import java.time.LocalDate;

public interface GetAvailableAppointmentsUseCase {
    AvailabilityResult get(String name, Long categoryId, Long professionalId, LocalDate date);
}
