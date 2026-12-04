package com.programacion2.turnosyreservas.appointment.domain.ports.in;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;

public interface ConfirmAppointmentHoldUseCase {
    AppointmentProcess confirm(String username, String holdId, String patientFirstName, String patientLastName);
}
