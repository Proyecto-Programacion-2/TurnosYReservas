package com.programacion2.turnosyreservas.appointment.infrastructure.rest.mapper;

import com.programacion2.turnosyreservas.appointment.application.exception.CatedraContractException;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentOccupancies;
import com.programacion2.turnosyreservas.appointment.domain.model.Occupancy;
import com.programacion2.turnosyreservas.appointment.domain.model.OccupancyStatus;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.AppointmentOccupanciesResponse;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.OccupancyResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OccupanciesMapper {

    public AppointmentOccupancies toDomain(AppointmentOccupanciesResponse response) {
        if (response == null || response.occupancies() == null) {
            throw new CatedraContractException("Catedra occupancies response is incomplete");
        }
        List<Occupancy> occupancies = new ArrayList<>();
        for (OccupancyResponse item : response.occupancies()) {
            if (item == null) {
                throw new CatedraContractException("Catedra occupancy item is null");
            }
            OccupancyStatus status = parseStatus(item.status());
            occupancies.add(new Occupancy(item.date(), item.startTime(), status, item.expiresAt()));
        }
        return new AppointmentOccupancies(response.professionalId(), response.from(), response.to(), occupancies);
    }

    private OccupancyStatus parseStatus(String status) {
        if (status == null) {
            throw new CatedraContractException("Catedra occupancy status is missing");
        }
        try {
            return OccupancyStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new CatedraContractException("Unknown Catedra occupancy status: " + status, ex);
        }
    }
}
