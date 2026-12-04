package com.programacion2.turnosyreservas.appointment.domain.ports.in;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;

import java.util.List;

public interface GetMyAppointmentsUseCase {
    List<AppointmentProcess> get(String username);
}
