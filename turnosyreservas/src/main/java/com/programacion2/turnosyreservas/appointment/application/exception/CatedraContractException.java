package com.programacion2.turnosyreservas.appointment.application.exception;

public class CatedraContractException extends RuntimeException {
    public CatedraContractException(String message) {
        super(message);
    }

    public CatedraContractException(String message, Throwable cause) {
        super(message, cause);
    }
}
