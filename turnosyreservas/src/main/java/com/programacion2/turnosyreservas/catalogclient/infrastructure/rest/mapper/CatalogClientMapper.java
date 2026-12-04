package com.programacion2.turnosyreservas.catalogclient.infrastructure.rest.mapper;

import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogCategory;
import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogProfessional;
import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogWeeklySchedule;
import com.programacion2.turnosyreservas.catalogclient.infrastructure.rest.dto.CatalogCategoryResponse;
import com.programacion2.turnosyreservas.catalogclient.infrastructure.rest.dto.CatalogProfessionalResponse;
import com.programacion2.turnosyreservas.catalogclient.infrastructure.rest.dto.CatalogWeeklyScheduleResponse;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class CatalogClientMapper {

    public CatalogCategory toDomain(CatalogCategoryResponse dto) {
        return new CatalogCategory(dto.id(), dto.name(), dto.description(), dto.enabled());
    }

    public CatalogProfessional toDomain(CatalogProfessionalResponse dto) {
        return new CatalogProfessional(dto.id(), dto.categoryId(), dto.firstName(), dto.lastName(), dto.enabled());
    }

    public CatalogWeeklySchedule toDomain(CatalogWeeklyScheduleResponse dto) {
        return new CatalogWeeklySchedule(
                dto.id(), dto.professionalId(), dto.dayOfWeek(),
                LocalTime.parse(dto.startTime()), LocalTime.parse(dto.endTime()),
                dto.slotDurationMinutes(), dto.enabled()
        );
    }
}
