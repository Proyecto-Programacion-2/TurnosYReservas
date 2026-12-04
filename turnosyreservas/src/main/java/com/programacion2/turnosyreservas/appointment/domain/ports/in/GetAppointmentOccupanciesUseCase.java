package com.programacion2.turnosyreservas.appointment.domain.ports.in;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentOccupancies;

import java.time.LocalDate;

public interface GetAppointmentOccupanciesUseCase {
    AppointmentOccupancies get(long professionalId, LocalDate from, LocalDate to);
}
