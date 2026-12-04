package com.programacion2.turnosyreservas.appointment.infrastructure.web.controller;

import com.programacion2.turnosyreservas.appointment.application.exception.AppointmentConflictException;
import com.programacion2.turnosyreservas.appointment.application.exception.AppointmentForbiddenException;
import com.programacion2.turnosyreservas.appointment.application.exception.AppointmentNotFoundException;
import com.programacion2.turnosyreservas.appointment.application.exception.AppointmentValidationException;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.CancelMyAppointmentUseCase;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.ConfirmAppointmentHoldUseCase;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.CreateAppointmentHoldUseCase;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.GetMyAppointmentsUseCase;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.SubmitAppointmentPhoneUseCase;
import com.programacion2.turnosyreservas.appointment.infrastructure.web.dto.AppointmentProcessResponse;
import com.programacion2.turnosyreservas.appointment.infrastructure.web.dto.CancelAppointmentWebRequest;
import com.programacion2.turnosyreservas.appointment.infrastructure.web.dto.ConfirmHoldWebRequest;
import com.programacion2.turnosyreservas.appointment.infrastructure.web.dto.CreateHoldWebRequest;
import com.programacion2.turnosyreservas.appointment.infrastructure.web.dto.SubmitPhoneWebRequest;
import com.programacion2.turnosyreservas.appointment.infrastructure.web.mapper.AppointmentWebMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final CreateAppointmentHoldUseCase createHoldUseCase;
    private final ConfirmAppointmentHoldUseCase confirmHoldUseCase;
    private final SubmitAppointmentPhoneUseCase submitPhoneUseCase;
    private final GetMyAppointmentsUseCase getMyAppointmentsUseCase;
    private final CancelMyAppointmentUseCase cancelMyAppointmentUseCase;
    private final AppointmentWebMapper mapper;

    public AppointmentController(CreateAppointmentHoldUseCase createHoldUseCase,
                                 ConfirmAppointmentHoldUseCase confirmHoldUseCase,
                                 SubmitAppointmentPhoneUseCase submitPhoneUseCase,
                                 GetMyAppointmentsUseCase getMyAppointmentsUseCase,
                                 CancelMyAppointmentUseCase cancelMyAppointmentUseCase,
                                 AppointmentWebMapper mapper) {
        this.createHoldUseCase = createHoldUseCase;
        this.confirmHoldUseCase = confirmHoldUseCase;
        this.submitPhoneUseCase = submitPhoneUseCase;
        this.getMyAppointmentsUseCase = getMyAppointmentsUseCase;
        this.cancelMyAppointmentUseCase = cancelMyAppointmentUseCase;
        this.mapper = mapper;
    }

    @PostMapping("/holds")
    public ResponseEntity<AppointmentProcessResponse> createHold(@RequestBody CreateHoldWebRequest request,
                                                                 Authentication authentication) {
        long professionalId = request.professionalId() == null ? 0L : request.professionalId();
        var result = createHoldUseCase.create(authentication.getName(), professionalId, request.date(), request.startTime());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(result));
    }

    @PostMapping("/holds/{holdId}/confirm")
    public AppointmentProcessResponse confirm(@PathVariable String holdId,
                                              @RequestBody ConfirmHoldWebRequest request,
                                              Authentication authentication) {
        String firstName = request == null ? null : request.patientFirstName();
        String lastName = request == null ? null : request.patientLastName();
        return mapper.toResponse(confirmHoldUseCase.confirm(authentication.getName(), holdId, firstName, lastName));
    }

    @PostMapping("/{reservationProcessId}/phone")
    public AppointmentProcessResponse submitPhone(@PathVariable String reservationProcessId,
                                                 @RequestBody SubmitPhoneWebRequest request,
                                                 Authentication authentication) {
        String phoneNumber = request == null ? null : request.phoneNumber();
        return mapper.toResponse(submitPhoneUseCase.submit(authentication.getName(), reservationProcessId, phoneNumber));
    }

    @GetMapping
    public List<AppointmentProcessResponse> mine(Authentication authentication) {
        return getMyAppointmentsUseCase.get(authentication.getName()).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/{reservationProcessId}/cancel")
    public AppointmentProcessResponse cancel(@PathVariable String reservationProcessId,
                                             @RequestBody(required = false) CancelAppointmentWebRequest request,
                                             Authentication authentication) {
        String reason = request != null ? request.reason() : null;
        return mapper.toResponse(cancelMyAppointmentUseCase.cancel(authentication.getName(), reservationProcessId, reason));
    }

    @ExceptionHandler(AppointmentValidationException.class)
    ResponseEntity<Map<String, String>> badRequest(AppointmentValidationException ex) {
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(AppointmentNotFoundException.class)
    ResponseEntity<Map<String, String>> notFound(AppointmentNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(AppointmentForbiddenException.class)
    ResponseEntity<Map<String, String>> forbidden(AppointmentForbiddenException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(AppointmentConflictException.class)
    ResponseEntity<Map<String, String>> conflict(AppointmentConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("code", ex.code(), "message", ex.getMessage()));
    }
}
