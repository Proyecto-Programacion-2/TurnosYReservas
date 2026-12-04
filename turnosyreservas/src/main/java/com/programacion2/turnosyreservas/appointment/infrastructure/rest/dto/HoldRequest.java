package com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto;

public record HoldRequest(long professionalId, String date, String startTime, String externalPatientId) {}
