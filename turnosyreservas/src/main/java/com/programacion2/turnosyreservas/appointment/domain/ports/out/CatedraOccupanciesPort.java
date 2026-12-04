package com.programacion2.turnosyreservas.appointment.domain.ports.out;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentOccupancies;

import java.time.LocalDate;

public interface CatedraOccupanciesPort {
    AppointmentOccupancies fetch(long professionalId, LocalDate from, LocalDate to);
}
