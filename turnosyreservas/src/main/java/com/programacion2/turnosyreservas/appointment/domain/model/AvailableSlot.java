package com.programacion2.turnosyreservas.appointment.domain.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record AvailableSlot(LocalDate date, LocalTime startTime, LocalTime endTime, int slotDurationMinutes) {
}
