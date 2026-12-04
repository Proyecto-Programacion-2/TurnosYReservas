package com.programacion2.turnosyreservas.appointment.domain.model;

import java.util.List;

public record ProfessionalAvailability(
        long professionalId,
        long categoryId,
        String firstName,
        String lastName,
        List<AvailableSlot> slots
) {
    public ProfessionalAvailability {
        slots = slots == null ? List.of() : List.copyOf(slots);
    }
}
