package com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProblemResponse(String code) {
}
