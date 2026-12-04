package com.programacion2.turnosyreservas.appointment.application.usecases;

import com.programacion2.turnosyreservas.appointment.application.exception.AppointmentValidationException;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcessStatus;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.CreateAppointmentHoldUseCase;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.AppointmentProcessRepositoryPort;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.CatedraAppointmentPort;
import com.programacion2.turnosyreservas.identity.application.exception.InvalidCredentialsException;
import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class CreateAppointmentHoldUseCaseImpl implements CreateAppointmentHoldUseCase {

    private final AppUserRepositoryPort userRepository;
    private final CatedraAppointmentPort catedraAppointmentPort;
    private final AppointmentProcessRepositoryPort processRepository;

    public CreateAppointmentHoldUseCaseImpl(AppUserRepositoryPort userRepository,
                                            CatedraAppointmentPort catedraAppointmentPort,
                                            AppointmentProcessRepositoryPort processRepository) {
        this.userRepository = userRepository;
        this.catedraAppointmentPort = catedraAppointmentPort;
        this.processRepository = processRepository;
    }

    @Override
    @Transactional
    public AppointmentProcess create(String username, long professionalId, LocalDate date, LocalTime startTime) {
        if (username == null || username.isBlank()) throw new AppointmentValidationException("username is required");
        if (professionalId <= 0) throw new AppointmentValidationException("professionalId must be positive");
        if (date == null) throw new AppointmentValidationException("date is required");
        if (startTime == null) throw new AppointmentValidationException("startTime is required");

        AppUser user = userRepository.findByLogin(username.trim().toLowerCase())
                .orElseThrow(() -> new InvalidCredentialsException());

        CatedraAppointmentPort.HoldResult hold = catedraAppointmentPort.createHold(
                professionalId, date, startTime, user.externalPatientId().toString());

        Instant now = Instant.now();
        AppointmentProcess process = new AppointmentProcess(
                null,
                user.id(),
                user.externalPatientId().toString(),
                professionalId,
                date,
                startTime,
                null,
                hold.holdId(),
                hold.reservationProcessId(),
                null,
                AppointmentProcessStatus.HELD,
                hold.expiresAt(),
                null,
                null,
                null,
                null,
                null,
                now,
                now
        );
        return processRepository.save(process);
    }
}
