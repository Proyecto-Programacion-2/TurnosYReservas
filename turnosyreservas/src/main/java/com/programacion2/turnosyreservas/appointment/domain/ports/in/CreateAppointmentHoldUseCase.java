package com.programacion2.turnosyreservas.appointment.domain.ports.in;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;

import java.time.LocalDate;
import java.time.LocalTime;

public interface CreateAppointmentHoldUseCase {
    AppointmentProcess create(String username, long professionalId, LocalDate date, LocalTime startTime);
}
