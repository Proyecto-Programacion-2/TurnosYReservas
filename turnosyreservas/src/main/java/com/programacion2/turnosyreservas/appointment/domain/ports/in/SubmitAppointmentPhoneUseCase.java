package com.programacion2.turnosyreservas.appointment.domain.ports.in;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;

public interface SubmitAppointmentPhoneUseCase {
    AppointmentProcess submit(String username, String reservationProcessId, String phoneNumber);
}
