package com.programacion2.turnosyreservas.catalogclient.domain.model;

import java.time.LocalTime;

public record CatalogWeeklySchedule(
        long id,
        long professionalId,
        String dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        int slotDurationMinutes,
        boolean enabled
) {
}
