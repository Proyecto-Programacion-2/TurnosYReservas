package com.programacion2.turnosyreservas.appointment.application.usecases;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentOccupancies;
import com.programacion2.turnosyreservas.appointment.domain.model.AvailabilityResult;
import com.programacion2.turnosyreservas.appointment.domain.model.AvailableSlot;
import com.programacion2.turnosyreservas.appointment.domain.model.Occupancy;
import com.programacion2.turnosyreservas.appointment.domain.model.ProfessionalAvailability;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.GetAvailableAppointmentsUseCase;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.GetAppointmentOccupanciesUseCase;
import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogProfessional;
import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogWeeklySchedule;
import com.programacion2.turnosyreservas.catalogclient.domain.ports.out.CatalogQueryPort;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class GetAvailableAppointmentsUseCaseImpl implements GetAvailableAppointmentsUseCase {

    private final CatalogQueryPort catalogQueryPort;
    private final GetAppointmentOccupanciesUseCase occupanciesUseCase;
    private final Clock clock;

    public GetAvailableAppointmentsUseCaseImpl(CatalogQueryPort catalogQueryPort,
                                               GetAppointmentOccupanciesUseCase occupanciesUseCase,
                                               Clock clock) {
        this.catalogQueryPort = catalogQueryPort;
        this.occupanciesUseCase = occupanciesUseCase;
        this.clock = clock;
    }

    @Override
    public AvailabilityResult get(String name, Long categoryId, Long professionalId, LocalDate date) {
        LocalDate effectiveDate = date != null ? date : LocalDate.now(clock);
        String normalizedName = name == null || name.isBlank() ? null : name.trim();

        List<CatalogProfessional> professionals = catalogQueryPort.professionals(normalizedName, categoryId, professionalId, true);
        List<ProfessionalAvailability> result = new ArrayList<>();

        for (CatalogProfessional professional : professionals) {
            List<CatalogWeeklySchedule> schedules = catalogQueryPort.weeklySchedules(professional.id());
            List<CatalogWeeklySchedule> daySchedules = schedules.stream()
                    .filter(s -> s.enabled())
                    .filter(s -> s.dayOfWeek().equalsIgnoreCase(effectiveDate.getDayOfWeek().name()))
                    .sorted(Comparator.comparing(CatalogWeeklySchedule::startTime))
                    .toList();

            if (daySchedules.isEmpty()) {
                result.add(new ProfessionalAvailability(professional.id(), professional.categoryId(),
                        professional.firstName(), professional.lastName(), List.of()));
                continue;
            }

            AppointmentOccupancies occupancies = occupanciesUseCase.get(professional.id(), effectiveDate, effectiveDate);
            Set<LocalTime> occupiedStarts = new HashSet<>();
            for (Occupancy occupancy : occupancies.occupancies()) {
                if (occupancy.date().equals(effectiveDate)) {
                    occupiedStarts.add(occupancy.startTime());
                }
            }

            List<AvailableSlot> slots = new ArrayList<>();
            for (CatalogWeeklySchedule schedule : daySchedules) {
                LocalTime cursor = schedule.startTime();
                while (!cursor.plusMinutes(schedule.slotDurationMinutes()).isAfter(schedule.endTime())) {
                    LocalTime slotEnd = cursor.plusMinutes(schedule.slotDurationMinutes());
                    if (!occupiedStarts.contains(cursor)) {
                        slots.add(new AvailableSlot(effectiveDate, cursor, slotEnd, schedule.slotDurationMinutes()));
                    }
                    cursor = slotEnd;
                }
            }
            result.add(new ProfessionalAvailability(professional.id(), professional.categoryId(),
                    professional.firstName(), professional.lastName(), slots));
        }

        return new AvailabilityResult(effectiveDate, normalizedName, categoryId, professionalId, result);
    }
}
