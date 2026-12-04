package com.programacion2.turnosyreservas.appointment.application.exception;

public class CatedraUnavailableException extends RuntimeException {
    public CatedraUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
