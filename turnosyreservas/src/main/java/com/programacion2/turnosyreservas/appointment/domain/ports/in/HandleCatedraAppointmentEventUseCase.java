package com.programacion2.turnosyreservas.appointment.domain.ports.in;

public interface HandleCatedraAppointmentEventUseCase {
    void handle(String payload, String context);
}
