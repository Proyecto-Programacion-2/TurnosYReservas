package com.programacion2.turnosyreservas.appointment.application.usecases;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentOccupancies;
import com.programacion2.turnosyreservas.appointment.domain.model.AvailabilityResult;
import com.programacion2.turnosyreservas.appointment.domain.model.Occupancy;
import com.programacion2.turnosyreservas.appointment.domain.model.OccupancyStatus;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.GetAppointmentOccupanciesUseCase;
import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogProfessional;
import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogWeeklySchedule;
import com.programacion2.turnosyreservas.catalogclient.domain.ports.out.CatalogQueryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetAvailableAppointmentsUseCaseImplTest {

    @Mock
    private CatalogQueryPort catalogQueryPort;
    @Mock
    private GetAppointmentOccupanciesUseCase occupanciesUseCase;

    @Test
    void returnsAvailableSlotsFilteringOccupiedOnesAndUsesDefaultDate() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneOffset.UTC);
        LocalDate date = LocalDate.of(2026, 12, 4); // FRIDAY
        when(catalogQueryPort.professionals("ana", 1L, null, true)).thenReturn(List.of(
                new CatalogProfessional(10L, 1L, "Ana", "Gomez", true)
        ));
        when(catalogQueryPort.weeklySchedules(10L)).thenReturn(List.of(
                new CatalogWeeklySchedule(1L, 10L, "FRIDAY", LocalTime.of(9, 0), LocalTime.of(10, 0), 30, true)
        ));
        when(occupanciesUseCase.get(10L, date, date)).thenReturn(new AppointmentOccupancies(
                10L, date, date, List.of(new Occupancy(date, LocalTime.of(9, 0), OccupancyStatus.CONFIRMED, null))
        ));

        GetAvailableAppointmentsUseCaseImpl useCase = new GetAvailableAppointmentsUseCaseImpl(catalogQueryPort, occupanciesUseCase, clock);
        AvailabilityResult result = useCase.get("ana", 1L, null, null);

        assertThat(result.date()).isEqualTo(date);
        assertThat(result.professionals()).hasSize(1);
        assertThat(result.professionals().get(0).slots()).hasSize(1);
        assertThat(result.professionals().get(0).slots().get(0).startTime()).isEqualTo(LocalTime.of(9, 30));
    }
}
