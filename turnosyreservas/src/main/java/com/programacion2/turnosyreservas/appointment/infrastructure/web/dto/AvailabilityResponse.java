package com.programacion2.turnosyreservas.appointment.infrastructure.web.dto;

import java.time.LocalDate;
import java.util.List;

public record AvailabilityResponse(
        LocalDate date,
        String name,
        Long categoryId,
        Long professionalId,
        List<ProfessionalAvailabilityResponse> professionals
) {
}
