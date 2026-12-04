package com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto;

public record CancelResponse(Long reservationId, String reservationProcessId, String status, String cancelledAt) {}
