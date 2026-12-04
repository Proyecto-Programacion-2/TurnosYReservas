package com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto;

public record ConfirmHoldRequest(String externalPatientId, String patientFirstName, String patientLastName) {}
