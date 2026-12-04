package com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto;

public record ConfirmHoldResponse(String reservationProcessId, String status, String expiresAt) {}
