package com.programacion2.turnosyreservas.appointment.infrastructure.kafka.dto;

public record AdditionalInformationSubmittedEvent(
        String eventId,
        String eventType,
        String groupId,
        String reservationProcessId,
        String holdId,
        String requestEventId,
        Information information,
        String occurredAt,
        int schemaVersion
) {
    public record Information(String phoneNumber) {}
}
