package com.programacion2.turnosyreservas.appointment.infrastructure.web.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateHoldWebRequest(Long professionalId, LocalDate date, LocalTime startTime) {}
