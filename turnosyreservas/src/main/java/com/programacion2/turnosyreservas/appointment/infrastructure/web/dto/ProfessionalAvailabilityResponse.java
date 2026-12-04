package com.programacion2.turnosyreservas.appointment.infrastructure.web.dto;

import java.util.List;

public record ProfessionalAvailabilityResponse(
        long professionalId,
        long categoryId,
        String firstName,
        String lastName,
        List<AvailableSlotResponse> slots
) {
}
