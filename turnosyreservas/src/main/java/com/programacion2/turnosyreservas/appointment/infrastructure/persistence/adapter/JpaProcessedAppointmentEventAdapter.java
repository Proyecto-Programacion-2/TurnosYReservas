package com.programacion2.turnosyreservas.appointment.infrastructure.persistence.adapter;

import com.programacion2.turnosyreservas.appointment.domain.ports.out.ProcessedAppointmentEventPort;
import com.programacion2.turnosyreservas.appointment.infrastructure.persistence.entity.ProcessedAppointmentEventEntity;
import com.programacion2.turnosyreservas.appointment.infrastructure.persistence.repository.ProcessedAppointmentEventJpaRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class JpaProcessedAppointmentEventAdapter implements ProcessedAppointmentEventPort {

    private final ProcessedAppointmentEventJpaRepository repository;

    public JpaProcessedAppointmentEventAdapter(ProcessedAppointmentEventJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean exists(String eventId) {
        return eventId != null && repository.existsById(eventId);
    }

    @Override
    public void markProcessed(String eventId, String eventType, String reservationProcessId) {
        if (eventId == null || eventId.isBlank()) return;
        if (repository.existsById(eventId)) return;
        ProcessedAppointmentEventEntity entity = new ProcessedAppointmentEventEntity();
        entity.setEventId(eventId);
        entity.setEventType(eventType);
        entity.setReservationProcessId(reservationProcessId);
        entity.setProcessedAt(Instant.now());
        repository.save(entity);
    }
}
