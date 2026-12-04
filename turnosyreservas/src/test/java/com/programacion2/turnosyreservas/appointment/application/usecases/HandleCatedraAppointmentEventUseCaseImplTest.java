package com.programacion2.turnosyreservas.appointment.application.usecases;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcessStatus;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.AppointmentProcessRepositoryPort;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.ProcessedAppointmentEventPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HandleCatedraAppointmentEventUseCaseImplTest {

    @Mock ProcessedAppointmentEventPort processedEventPort;
    @Mock AppointmentProcessRepositoryPort processRepository;

    @Test
    void storesRequestEventIdAndMarksEventProcessed() {
        when(processedEventPort.exists("evt-1")).thenReturn(false);
        AppointmentProcess process = new AppointmentProcess(1L, 10L, "u-1", 15L, LocalDate.parse("2026-09-14"), LocalTime.parse("09:30"), null,
                "hold-1", "proc-1", null, AppointmentProcessStatus.WAITING_FOR_PHONE, Instant.parse("2026-09-10T14:44:50Z"),
                "Juan", "Perez", null, null, null, Instant.now(), Instant.now());
        when(processRepository.findByReservationProcessId("proc-1")).thenReturn(Optional.of(process));

        HandleCatedraAppointmentEventUseCaseImpl useCase = new HandleCatedraAppointmentEventUseCaseImpl(new JsonMapper(), processedEventPort, processRepository);
        useCase.handle("{" +
                "\"eventId\":\"evt-1\"," +
                "\"eventType\":\"AdditionalInformationRequested\"," +
                "\"reservationProcessId\":\"proc-1\"," +
                "\"requestEventId\":\"req-1\"," +
                "\"expiresAt\":\"2026-09-10T14:44:50Z\"}", "test");

        ArgumentCaptor<AppointmentProcess> captor = ArgumentCaptor.forClass(AppointmentProcess.class);
        verify(processRepository).save(captor.capture());
        assertThat(captor.getValue().lastRequestEventId()).isEqualTo("req-1");
        assertThat(captor.getValue().status()).isEqualTo(AppointmentProcessStatus.WAITING_FOR_PHONE);
        verify(processedEventPort).markProcessed("evt-1", "AdditionalInformationRequested", "proc-1");
    }

    @Test
    void ignoresDuplicateEvent() {
        when(processedEventPort.exists("evt-1")).thenReturn(true);
        HandleCatedraAppointmentEventUseCaseImpl useCase = new HandleCatedraAppointmentEventUseCaseImpl(new JsonMapper(), processedEventPort, processRepository);
        useCase.handle("{\"eventId\":\"evt-1\",\"eventType\":\"AppointmentConfirmed\",\"reservationProcessId\":\"proc-1\"}", "test");
        verify(processRepository, never()).save(any());
    }
}
