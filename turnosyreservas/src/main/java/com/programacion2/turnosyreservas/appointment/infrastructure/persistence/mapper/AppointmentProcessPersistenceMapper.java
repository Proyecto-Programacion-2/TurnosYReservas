package com.programacion2.turnosyreservas.appointment.infrastructure.persistence.mapper;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;
import com.programacion2.turnosyreservas.appointment.infrastructure.persistence.entity.AppointmentProcessEntity;
import org.springframework.stereotype.Component;

@Component
public class AppointmentProcessPersistenceMapper {

    public AppointmentProcess toDomain(AppointmentProcessEntity e) {
        return new AppointmentProcess(
                e.getId(), e.getUserId(), e.getExternalPatientId(), e.getProfessionalId(),
                e.getAppointmentDate(), e.getStartTime(), e.getEndTime(), e.getHoldId(),
                e.getReservationProcessId(), e.getReservationId(), e.getStatus(), e.getExpiresAt(),
                e.getPatientFirstName(), e.getPatientLastName(), e.getPatientPhone(),
                e.getLastRequestEventId(), e.getLastReason(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    public AppointmentProcessEntity toEntity(AppointmentProcess p) {
        AppointmentProcessEntity e = new AppointmentProcessEntity();
        e.setId(p.id());
        e.setUserId(p.userId());
        e.setExternalPatientId(p.externalPatientId());
        e.setProfessionalId(p.professionalId());
        e.setAppointmentDate(p.appointmentDate());
        e.setStartTime(p.startTime());
        e.setEndTime(p.endTime());
        e.setHoldId(p.holdId());
        e.setReservationProcessId(p.reservationProcessId());
        e.setReservationId(p.reservationId());
        e.setStatus(p.status());
        e.setExpiresAt(p.expiresAt());
        e.setPatientFirstName(p.patientFirstName());
        e.setPatientLastName(p.patientLastName());
        e.setPatientPhone(p.patientPhone());
        e.setLastRequestEventId(p.lastRequestEventId());
        e.setLastReason(p.lastReason());
        e.setCreatedAt(p.createdAt());
        e.setUpdatedAt(p.updatedAt());
        return e;
    }
}
