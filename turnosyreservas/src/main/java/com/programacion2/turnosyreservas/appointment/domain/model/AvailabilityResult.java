package com.programacion2.turnosyreservas.appointment.domain.model;

import java.time.LocalDate;
import java.util.List;

public record AvailabilityResult(
        LocalDate date,
        String name,
        Long categoryId,
        Long professionalId,
        List<ProfessionalAvailability> professionals
) {
    public AvailabilityResult {
        professionals = professionals == null ? List.of() : List.copyOf(professionals);
    }
}
