package com.programacion2.turnosyreservas.appointment.application.usecases;

import com.programacion2.turnosyreservas.appointment.application.exception.AppointmentNotFoundException;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcessStatus;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.CancelMyAppointmentUseCase;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.AppointmentProcessRepositoryPort;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.CatedraAppointmentPort;
import com.programacion2.turnosyreservas.identity.application.exception.InvalidCredentialsException;
import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class CancelMyAppointmentUseCaseImpl implements CancelMyAppointmentUseCase {

    private final AppUserRepositoryPort userRepository;
    private final AppointmentProcessRepositoryPort processRepository;
    private final CatedraAppointmentPort catedraAppointmentPort;

    public CancelMyAppointmentUseCaseImpl(AppUserRepositoryPort userRepository,
                                          AppointmentProcessRepositoryPort processRepository,
                                          CatedraAppointmentPort catedraAppointmentPort) {
        this.userRepository = userRepository;
        this.processRepository = processRepository;
        this.catedraAppointmentPort = catedraAppointmentPort;
    }

    @Override
    @Transactional
    public AppointmentProcess cancel(String username, String reservationProcessId, String reason) {
        AppUser user = userRepository.findByLogin(username.trim().toLowerCase())
                .orElseThrow(() -> new InvalidCredentialsException());
        AppointmentProcess process = processRepository.findByReservationProcessIdAndUserId(reservationProcessId, user.id())
                .orElseThrow(() -> new AppointmentNotFoundException("Appointment process not found"));
        if (process.status() == AppointmentProcessStatus.CANCELLED) {
            return process;
        }

        CatedraAppointmentPort.CancelResult result = catedraAppointmentPort.cancel(reservationProcessId, reason);
        Instant now = Instant.now();
        AppointmentProcess updated = new AppointmentProcess(
                process.id(), process.userId(), process.externalPatientId(), process.professionalId(),
                process.appointmentDate(), process.startTime(), process.endTime(), process.holdId(),
                process.reservationProcessId(), result.reservationId() != null ? result.reservationId() : process.reservationId(),
                AppointmentProcessStatus.CANCELLED, process.expiresAt(),
                process.patientFirstName(), process.patientLastName(), process.patientPhone(),
                process.lastRequestEventId(), reason, process.createdAt(), now
        );
        return processRepository.save(updated);
    }
}
