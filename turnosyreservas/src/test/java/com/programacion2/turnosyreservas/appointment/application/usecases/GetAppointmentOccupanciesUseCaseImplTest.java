package com.programacion2.turnosyreservas.appointment.application.usecases;

import com.programacion2.turnosyreservas.appointment.application.exception.CatedraContractException;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentOccupancies;
import com.programacion2.turnosyreservas.appointment.domain.model.Occupancy;
import com.programacion2.turnosyreservas.appointment.domain.model.OccupancyStatus;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.CatedraOccupanciesPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetAppointmentOccupanciesUseCaseImplTest {

    @Mock
    private CatedraOccupanciesPort port;

    private GetAppointmentOccupanciesUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetAppointmentOccupanciesUseCaseImpl(port);
    }

    @Test
    void confirmedPrevailsOverHeldForSameSlot() {
        LocalDate date = LocalDate.of(2026, 9, 14);
        LocalTime time = LocalTime.of(9, 30);
        Occupancy held = new Occupancy(date, time, OccupancyStatus.HELD, Instant.parse("2026-09-10T14:44:50Z"));
        Occupancy confirmed = new Occupancy(date, time, OccupancyStatus.CONFIRMED, null);
        when(port.fetch(15, date, date)).thenReturn(new AppointmentOccupancies(15, date, date, List.of(held, confirmed)));

        AppointmentOccupancies result = useCase.get(15, date, date);

        assertThat(result.occupancies()).containsExactly(confirmed);
    }

    @Test
    void rejectsUnknownStatusFromCatedraAsContractError() {
        LocalDate date = LocalDate.of(2026, 9, 14);
        AppointmentOccupancies remote = new AppointmentOccupancies(
                15,
                date,
                date,
                List.of(new Occupancy(date, LocalTime.NOON, null, null))
        );
        when(port.fetch(15, date, date)).thenReturn(remote);

        assertThatThrownBy(() -> useCase.get(15, date, date))
                .isInstanceOf(CatedraContractException.class);
    }

    @Test
    void rejectsHeldWithoutExpiration() {
        LocalDate date = LocalDate.of(2026, 9, 14);
        AppointmentOccupancies remote = new AppointmentOccupancies(
                15,
                date,
                date,
                List.of(new Occupancy(date, LocalTime.NOON, OccupancyStatus.HELD, null))
        );
        when(port.fetch(15, date, date)).thenReturn(remote);

        assertThatThrownBy(() -> useCase.get(15, date, date))
                .isInstanceOf(CatedraContractException.class);
    }
}
