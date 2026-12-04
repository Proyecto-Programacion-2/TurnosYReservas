package com.programacion2.turnosyreservas.appointment.domain.ports.out;

public interface AppointmentPhonePublisherPort {
    void publishPhoneSubmitted(PhoneSubmission submission);

    record PhoneSubmission(
            String eventId,
            String groupId,
            String reservationProcessId,
            String holdId,
            String requestEventId,
            String phoneNumber,
            String occurredAt
    ) {}
}
