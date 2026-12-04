package com.programacion2.turnosyreservas.appointment.domain.ports.out;

public interface ProcessedAppointmentEventPort {
    boolean exists(String eventId);

    void markProcessed(String eventId, String eventType, String reservationProcessId);
}
