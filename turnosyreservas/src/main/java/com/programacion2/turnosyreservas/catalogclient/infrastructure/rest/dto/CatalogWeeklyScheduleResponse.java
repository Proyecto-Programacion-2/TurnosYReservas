package com.programacion2.turnosyreservas.catalogclient.infrastructure.rest.dto;

public record CatalogWeeklyScheduleResponse(
        long id,
        long professionalId,
        String dayOfWeek,
        String startTime,
        String endTime,
        int slotDurationMinutes,
        boolean enabled
) {
}
