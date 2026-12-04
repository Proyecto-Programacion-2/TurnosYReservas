package com.programacion2.turnosyreservas.appointment.domain.model;

import java.time.LocalDate;
import java.util.List;

public record AppointmentOccupancies(
        long professionalId,
        LocalDate from,
        LocalDate to,
        List<Occupancy> occupancies
) {
    public AppointmentOccupancies {
        if (professionalId <= 0) {
            throw new IllegalArgumentException("professionalId must be positive");
        }
        if (from == null || to == null) {
            throw new IllegalArgumentException("from and to are required");
        }
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("to cannot be before from");
        }
        occupancies = occupancies == null ? List.of() : List.copyOf(occupancies);
    }
}
