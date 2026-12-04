package com.programacion2.turnosyreservas.appointment.infrastructure.persistence.repository;

import com.programacion2.turnosyreservas.appointment.infrastructure.persistence.entity.ProcessedAppointmentEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedAppointmentEventJpaRepository extends JpaRepository<ProcessedAppointmentEventEntity, String> {
}
