package com.programacion2.turnosyreservas.catalogclient.application.exception;

public class CatalogServiceException extends RuntimeException {
    public CatalogServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public CatalogServiceException(String message) {
        super(message);
    }
}
