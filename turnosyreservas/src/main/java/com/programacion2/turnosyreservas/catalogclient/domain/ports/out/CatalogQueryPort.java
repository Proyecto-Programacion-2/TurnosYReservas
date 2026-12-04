package com.programacion2.turnosyreservas.catalogclient.domain.ports.out;

import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogCategory;
import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogProfessional;
import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogWeeklySchedule;

import java.util.List;

public interface CatalogQueryPort {
    List<CatalogCategory> categories();

    List<CatalogProfessional> professionals(String name, Long categoryId, Long professionalId, Boolean enabled);

    List<CatalogWeeklySchedule> weeklySchedules(long professionalId);
}
