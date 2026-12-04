package com.programacion2.turnosyreservas.appointment.application.usecases;

import com.programacion2.turnosyreservas.appointment.application.exception.AppointmentNotFoundException;
import com.programacion2.turnosyreservas.appointment.application.exception.AppointmentValidationException;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcessStatus;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.ConfirmAppointmentHoldUseCase;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.AppointmentProcessRepositoryPort;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.CatedraAppointmentPort;
import com.programacion2.turnosyreservas.identity.application.exception.InvalidCredentialsException;
import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ConfirmAppointmentHoldUseCaseImpl implements ConfirmAppointmentHoldUseCase {

    private final AppUserRepositoryPort userRepository;
    private final AppointmentProcessRepositoryPort processRepository;
    private final CatedraAppointmentPort catedraAppointmentPort;

    public ConfirmAppointmentHoldUseCaseImpl(AppUserRepositoryPort userRepository,
                                             AppointmentProcessRepositoryPort processRepository,
                                             CatedraAppointmentPort catedraAppointmentPort) {
        this.userRepository = userRepository;
        this.processRepository = processRepository;
        this.catedraAppointmentPort = catedraAppointmentPort;
    }

    @Override
    @Transactional
    public AppointmentProcess confirm(String username, String holdId, String patientFirstName, String patientLastName) {
        if (holdId == null || holdId.isBlank()) throw new AppointmentValidationException("holdId is required");
        if (patientFirstName == null || patientFirstName.isBlank()) throw new AppointmentValidationException("patientFirstName is required");
        if (patientLastName == null || patientLastName.isBlank()) throw new AppointmentValidationException("patientLastName is required");
        AppUser user = userRepository.findByLogin(username.trim().toLowerCase())
                .orElseThrow(() -> new InvalidCredentialsException());
        AppointmentProcess process = processRepository.findByHoldIdAndUserId(holdId, user.id())
                .orElseThrow(() -> new AppointmentNotFoundException("Appointment process not found"));
        if (process.status() != AppointmentProcessStatus.HELD) {
            throw new AppointmentValidationException("Hold is not in confirmable state");
        }

        CatedraAppointmentPort.ConfirmResult result = catedraAppointmentPort.confirmHold(
                holdId, user.externalPatientId().toString(), patientFirstName.trim(), patientLastName.trim());
        Instant now = Instant.now();
        AppointmentProcess updated = new AppointmentProcess(
                process.id(), process.userId(), process.externalPatientId(), process.professionalId(),
                process.appointmentDate(), process.startTime(), process.endTime(), process.holdId(),
                result.reservationProcessId() != null ? result.reservationProcessId() : process.reservationProcessId(),
                process.reservationId(), AppointmentProcessStatus.WAITING_FOR_PHONE,
                result.expiresAt() != null ? result.expiresAt() : process.expiresAt(),
                patientFirstName.trim(), patientLastName.trim(), process.patientPhone(),
                process.lastRequestEventId(), process.lastReason(), process.createdAt(), now
        );
        return processRepository.save(updated);
    }
}
