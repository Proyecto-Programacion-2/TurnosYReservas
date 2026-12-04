package com.programacion2.turnosyreservas.appointment.domain.ports.in;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;

public interface CancelMyAppointmentUseCase {
    AppointmentProcess cancel(String username, String reservationProcessId, String reason);
}
