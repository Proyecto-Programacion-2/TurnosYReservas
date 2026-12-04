package com.programacion2.turnosyreservas.appointment.application.usecases;

import com.programacion2.turnosyreservas.appointment.application.exception.AppointmentNotFoundException;
import com.programacion2.turnosyreservas.appointment.application.exception.AppointmentValidationException;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcessStatus;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.SubmitAppointmentPhoneUseCase;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.AppointmentPhonePublisherPort;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.AppointmentProcessRepositoryPort;
import com.programacion2.turnosyreservas.identity.application.exception.InvalidCredentialsException;
import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import com.programacion2.turnosyreservas.shared.infrastructure.config.IntegrationProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class SubmitAppointmentPhoneUseCaseImpl implements SubmitAppointmentPhoneUseCase {

    private final AppUserRepositoryPort userRepository;
    private final AppointmentProcessRepositoryPort processRepository;
    private final AppointmentPhonePublisherPort publisherPort;
    private final IntegrationProperties integrationProperties;

    public SubmitAppointmentPhoneUseCaseImpl(AppUserRepositoryPort userRepository,
                                             AppointmentProcessRepositoryPort processRepository,
                                             AppointmentPhonePublisherPort publisherPort,
                                             IntegrationProperties integrationProperties) {
        this.userRepository = userRepository;
        this.processRepository = processRepository;
        this.publisherPort = publisherPort;
        this.integrationProperties = integrationProperties;
    }

    @Override
    @Transactional
    public AppointmentProcess submit(String username, String reservationProcessId, String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new AppointmentValidationException("phoneNumber is required");
        }
        AppUser user = userRepository.findByLogin(username.trim().toLowerCase())
                .orElseThrow(() -> new InvalidCredentialsException());
        AppointmentProcess process = processRepository.findByReservationProcessIdAndUserId(reservationProcessId, user.id())
                .orElseThrow(() -> new AppointmentNotFoundException("Appointment process not found"));
        if (process.status() != AppointmentProcessStatus.WAITING_FOR_PHONE) {
            throw new AppointmentValidationException("Appointment is not waiting for phone");
        }
        if (process.lastRequestEventId() == null || process.lastRequestEventId().isBlank()) {
            throw new AppointmentValidationException("Appointment has no requestEventId yet");
        }

        String eventId = UUID.randomUUID().toString();
        publisherPort.publishPhoneSubmitted(new AppointmentPhonePublisherPort.PhoneSubmission(
                eventId,
                integrationProperties.groupId(),
                process.reservationProcessId(),
                process.holdId(),
                process.lastRequestEventId(),
                phoneNumber.trim(),
                Instant.now().toString()
        ));

        Instant now = Instant.now();
        AppointmentProcess updated = new AppointmentProcess(
                process.id(), process.userId(), process.externalPatientId(), process.professionalId(),
                process.appointmentDate(), process.startTime(), process.endTime(), process.holdId(),
                process.reservationProcessId(), process.reservationId(), process.status(), process.expiresAt(),
                process.patientFirstName(), process.patientLastName(), phoneNumber.trim(),
                process.lastRequestEventId(), process.lastReason(), process.createdAt(), now
        );
        return processRepository.save(updated);
    }
}
