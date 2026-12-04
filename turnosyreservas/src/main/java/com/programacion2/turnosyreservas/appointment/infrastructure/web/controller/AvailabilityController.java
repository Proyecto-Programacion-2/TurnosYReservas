package com.programacion2.turnosyreservas.appointment.infrastructure.web.controller;

import com.programacion2.turnosyreservas.appointment.domain.ports.in.GetAvailableAppointmentsUseCase;
import com.programacion2.turnosyreservas.appointment.infrastructure.web.dto.AvailabilityResponse;
import com.programacion2.turnosyreservas.appointment.infrastructure.web.mapper.AvailabilityWebMapper;
import com.programacion2.turnosyreservas.catalogclient.application.exception.CatalogServiceException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AvailabilityController {

    private final GetAvailableAppointmentsUseCase useCase;
    private final AvailabilityWebMapper mapper;

    public AvailabilityController(GetAvailableAppointmentsUseCase useCase, AvailabilityWebMapper mapper) {
        this.useCase = useCase;
        this.mapper = mapper;
    }

    @GetMapping("/availability")
    public AvailabilityResponse availability(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long professionalId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return mapper.toResponse(useCase.get(name, categoryId, professionalId, date));
    }

    @ExceptionHandler(CatalogServiceException.class)
    ResponseEntity<Map<String, String>> catalogUnavailable(CatalogServiceException ex) {
        return ResponseEntity.status(503).body(Map.of("message", "Catalog service unavailable"));
    }
}
