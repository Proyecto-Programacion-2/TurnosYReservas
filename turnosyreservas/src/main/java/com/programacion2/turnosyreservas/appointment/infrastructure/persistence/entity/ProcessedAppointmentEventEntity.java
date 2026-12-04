package com.programacion2.turnosyreservas.appointment.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "processed_appointment_event", schema = "turnos")
public class ProcessedAppointmentEventEntity {

    @Id
    @Column(name = "event_id", length = 128)
    private String eventId;

    @Column(name = "event_type", length = 100)
    private String eventType;

    @Column(name = "reservation_process_id", length = 100)
    private String reservationProcessId;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getReservationProcessId() { return reservationProcessId; }
    public void setReservationProcessId(String reservationProcessId) { this.reservationProcessId = reservationProcessId; }
    public Instant getProcessedAt() { return processedAt; }
    public void setProcessedAt(Instant processedAt) { this.processedAt = processedAt; }
}
