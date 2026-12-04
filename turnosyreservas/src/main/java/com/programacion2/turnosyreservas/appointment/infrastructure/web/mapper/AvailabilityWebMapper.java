package com.programacion2.turnosyreservas.appointment.infrastructure.web.mapper;

import com.programacion2.turnosyreservas.appointment.domain.model.AvailabilityResult;
import com.programacion2.turnosyreservas.appointment.infrastructure.web.dto.AvailabilityResponse;
import com.programacion2.turnosyreservas.appointment.infrastructure.web.dto.AvailableSlotResponse;
import com.programacion2.turnosyreservas.appointment.infrastructure.web.dto.ProfessionalAvailabilityResponse;
import org.springframework.stereotype.Component;

@Component
public class AvailabilityWebMapper {
    public AvailabilityResponse toResponse(AvailabilityResult result) {
        return new AvailabilityResponse(
                result.date(),
                result.name(),
                result.categoryId(),
                result.professionalId(),
                result.professionals().stream()
                        .map(p -> new ProfessionalAvailabilityResponse(
                                p.professionalId(), p.categoryId(), p.firstName(), p.lastName(),
                                p.slots().stream().map(s -> new AvailableSlotResponse(s.date(), s.startTime(), s.endTime(), s.slotDurationMinutes())).toList()
                        ))
                        .toList()
        );
    }
}
