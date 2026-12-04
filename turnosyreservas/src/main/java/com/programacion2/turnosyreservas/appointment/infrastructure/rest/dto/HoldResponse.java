package com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto;

public record HoldResponse(String holdId, String reservationProcessId, String status, String expiresAt) {}
