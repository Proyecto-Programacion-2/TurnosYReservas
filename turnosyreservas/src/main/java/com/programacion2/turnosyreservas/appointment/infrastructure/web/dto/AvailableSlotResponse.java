package com.programacion2.turnosyreservas.appointment.infrastructure.web.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record AvailableSlotResponse(LocalDate date, LocalTime startTime, LocalTime endTime, int slotDurationMinutes) {
}
