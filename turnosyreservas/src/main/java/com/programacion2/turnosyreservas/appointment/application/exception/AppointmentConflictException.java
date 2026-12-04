package com.programacion2.turnosyreservas.appointment.application.exception;

public class AppointmentConflictException extends RuntimeException {
    private final String code;

    public AppointmentConflictException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
