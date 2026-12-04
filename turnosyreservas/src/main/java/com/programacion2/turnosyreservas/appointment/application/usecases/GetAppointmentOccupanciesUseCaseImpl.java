package com.programacion2.turnosyreservas.appointment.application.usecases;

import com.programacion2.turnosyreservas.appointment.application.exception.CatedraContractException;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentOccupancies;
import com.programacion2.turnosyreservas.appointment.domain.model.Occupancy;
import com.programacion2.turnosyreservas.appointment.domain.model.OccupancyStatus;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.GetAppointmentOccupanciesUseCase;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.CatedraOccupanciesPort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class GetAppointmentOccupanciesUseCaseImpl implements GetAppointmentOccupanciesUseCase {

    private final CatedraOccupanciesPort catedraOccupanciesPort;

    public GetAppointmentOccupanciesUseCaseImpl(CatedraOccupanciesPort catedraOccupanciesPort) {
        this.catedraOccupanciesPort = catedraOccupanciesPort;
    }

    @Override
    public AppointmentOccupancies get(long professionalId, LocalDate from, LocalDate to) {
        AppointmentOccupancies remote = catedraOccupanciesPort.fetch(professionalId, from, to);
        validateRemote(remote, professionalId, from, to);

        // Regla de negocio del contexto turnos: CONFIRMED prevalece sobre HELD.
        Map<SlotKey, Occupancy> bySlot = new LinkedHashMap<>();
        for (Occupancy occupancy : remote.occupancies()) {
            SlotKey key = new SlotKey(occupancy.date(), occupancy.startTime());
            Occupancy current = bySlot.get(key);
            if (current == null || current.status() == OccupancyStatus.HELD) {
                bySlot.put(key, occupancy);
            }
        }

        return new AppointmentOccupancies(
                remote.professionalId(),
                remote.from(),
                remote.to(),
                List.copyOf(bySlot.values())
        );
    }

    private void validateRemote(AppointmentOccupancies remote, long professionalId, LocalDate from, LocalDate to) {
        if (remote.professionalId() != professionalId
                || !Objects.equals(remote.from(), from)
                || !Objects.equals(remote.to(), to)) {
            throw new CatedraContractException("Catedra occupancies echo does not match the request");
        }
        for (Occupancy occupancy : remote.occupancies()) {
            if (occupancy.date() == null || occupancy.startTime() == null || occupancy.status() == null) {
                throw new CatedraContractException("Catedra occupancy has missing required fields");
            }
            if (occupancy.status() == OccupancyStatus.HELD && occupancy.expiresAt() == null) {
                throw new CatedraContractException("HELD occupancy must include expiresAt");
            }
            if (occupancy.status() == OccupancyStatus.CONFIRMED && occupancy.expiresAt() != null) {
                throw new CatedraContractException("CONFIRMED occupancy must not include expiresAt");
            }
            if (occupancy.date().isBefore(from) || occupancy.date().isAfter(to)) {
                throw new CatedraContractException("Catedra occupancy date is outside the requested range");
            }
        }
    }

    private record SlotKey(LocalDate date, LocalTime startTime) {
    }
}
