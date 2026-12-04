package com.programacion2.turnosyreservas.appointment.application.usecases;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcessStatus;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.AppointmentProcessRepositoryPort;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.CatedraAppointmentPort;
import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateAppointmentHoldUseCaseImplTest {

    @Mock AppUserRepositoryPort userRepository;
    @Mock CatedraAppointmentPort catedraAppointmentPort;
    @Mock AppointmentProcessRepositoryPort processRepository;

    @Test
    void createsHoldAndPersistsLocalProcess() {
        UUID external = UUID.randomUUID();
        when(userRepository.findByLogin("admin")).thenReturn(Optional.of(new AppUser(1L, "admin", "h", "A", "D", null, null, "es", true, external, Set.of("ROLE_USER"), "s", Instant.now(), "s", Instant.now())));
        when(catedraAppointmentPort.createHold(15L, LocalDate.parse("2026-09-14"), LocalTime.parse("09:30"), external.toString()))
                .thenReturn(new CatedraAppointmentPort.HoldResult("hold-1", "proc-1", "HELD", Instant.parse("2026-09-10T14:44:50Z")));
        when(processRepository.save(any())).thenAnswer(inv -> {
            AppointmentProcess p = inv.getArgument(0);
            return new AppointmentProcess(99L, p.userId(), p.externalPatientId(), p.professionalId(), p.appointmentDate(), p.startTime(), p.endTime(), p.holdId(), p.reservationProcessId(), p.reservationId(), p.status(), p.expiresAt(), p.patientFirstName(), p.patientLastName(), p.patientPhone(), p.lastRequestEventId(), p.lastReason(), p.createdAt(), p.updatedAt());
        });

        CreateAppointmentHoldUseCaseImpl useCase = new CreateAppointmentHoldUseCaseImpl(userRepository, catedraAppointmentPort, processRepository);
        AppointmentProcess result = useCase.create("admin", 15L, LocalDate.parse("2026-09-14"), LocalTime.parse("09:30"));

        assertThat(result.status()).isEqualTo(AppointmentProcessStatus.HELD);
        assertThat(result.holdId()).isEqualTo("hold-1");
        assertThat(result.reservationProcessId()).isEqualTo("proc-1");
        verify(processRepository).save(any(AppointmentProcess.class));
    }
}
