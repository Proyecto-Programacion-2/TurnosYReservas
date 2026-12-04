package com.programacion2.turnosyreservas.appointment.application.exception;

public class AppointmentForbiddenException extends RuntimeException {
    public AppointmentForbiddenException(String message) {
        super(message);
    }
}
