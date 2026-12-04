package com.programacion2.turnosyreservas.appointment.infrastructure.web.mapper;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;
import com.programacion2.turnosyreservas.appointment.infrastructure.web.dto.AppointmentProcessResponse;
import org.springframework.stereotype.Component;

@Component
public class AppointmentWebMapper {
    public AppointmentProcessResponse toResponse(AppointmentProcess p) {
        return new AppointmentProcessResponse(
                p.id(),
                p.professionalId(),
                p.appointmentDate(),
                p.startTime(),
                p.endTime(),
                p.holdId(),
                p.reservationProcessId(),
                p.reservationId(),
                p.status().name(),
                p.expiresAt(),
                p.patientFirstName(),
                p.patientLastName(),
                p.patientPhone(),
                p.lastReason(),
                p.createdAt(),
                p.updatedAt()
        );
    }
}
