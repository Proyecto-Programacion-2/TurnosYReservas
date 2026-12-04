package com.programacion2.turnosyreservas.appointment.application.usecases;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcessStatus;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.HandleCatedraAppointmentEventUseCase;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.AppointmentProcessRepositoryPort;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.ProcessedAppointmentEventPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Optional;

@Service
public class HandleCatedraAppointmentEventUseCaseImpl implements HandleCatedraAppointmentEventUseCase {

    private final JsonMapper jsonMapper;
    private final ProcessedAppointmentEventPort processedEventPort;
    private final AppointmentProcessRepositoryPort processRepository;

    public HandleCatedraAppointmentEventUseCaseImpl(JsonMapper jsonMapper,
                                                    ProcessedAppointmentEventPort processedEventPort,
                                                    AppointmentProcessRepositoryPort processRepository) {
        this.jsonMapper = jsonMapper;
        this.processedEventPort = processedEventPort;
        this.processRepository = processRepository;
    }

    @Override
    @Transactional
    public void handle(String payload, String context) {
        JsonNode root = jsonMapper.readTree(payload);
        String eventId = text(root, "eventId");
        String eventType = text(root, "eventType");
        String reservationProcessId = text(root, "reservationProcessId");

        if (eventId == null || eventId.isBlank()) return;
        if (processedEventPort.exists(eventId)) return;
        if (reservationProcessId == null || reservationProcessId.isBlank()) {
            processedEventPort.markProcessed(eventId, eventType, null);
            return;
        }

        Optional<AppointmentProcess> maybe = processRepository.findByReservationProcessId(reservationProcessId);
        if (maybe.isEmpty()) {
            processedEventPort.markProcessed(eventId, eventType, reservationProcessId);
            return;
        }

        AppointmentProcess p = maybe.get();
        Instant now = Instant.now();
        AppointmentProcess updated = p;

        if ("AdditionalInformationRequested".equals(eventType)) {
            if (!p.isFinal()) {
                updated = withStatus(p, AppointmentProcessStatus.WAITING_FOR_PHONE,
                        p.reservationId(), text(root, "requestEventId"), p.lastReason(), p.patientPhone(), parseInstantOr(text(root, "expiresAt"), p.expiresAt()), now);
            }
        } else if ("AppointmentConfirmed".equals(eventType)) {
            if (p.status() != AppointmentProcessStatus.CANCELLED) {
                Long reservationId = root.hasNonNull("reservationId") ? root.get("reservationId").asLong() : p.reservationId();
                updated = withStatus(p, AppointmentProcessStatus.CONFIRMED,
                        reservationId, valueOr(p.lastRequestEventId(), text(root, "requestEventId")), null, p.patientPhone(), p.expiresAt(), now);
            }
        } else if ("AdditionalInformationRejected".equals(eventType)) {
            if (!p.isFinal()) {
                updated = withStatus(p, AppointmentProcessStatus.WAITING_FOR_PHONE,
                        p.reservationId(), valueOr(p.lastRequestEventId(), text(root, "requestEventId")),
                        text(root, "reason"), p.patientPhone(), parseInstantOr(text(root, "expiresAt"), p.expiresAt()), now);
            }
        } else if ("AppointmentProcessExpired".equals(eventType)) {
            if (p.status() != AppointmentProcessStatus.CONFIRMED && p.status() != AppointmentProcessStatus.CANCELLED) {
                updated = withStatus(p, AppointmentProcessStatus.EXPIRED,
                        p.reservationId(), valueOr(p.lastRequestEventId(), text(root, "requestEventId")), text(root, "reason"), p.patientPhone(), p.expiresAt(), now);
            }
        } else if ("AppointmentProcessInvalid".equals(eventType)) {
            if (p.status() != AppointmentProcessStatus.CONFIRMED && p.status() != AppointmentProcessStatus.CANCELLED) {
                updated = withStatus(p, AppointmentProcessStatus.INVALID,
                        p.reservationId(), valueOr(p.lastRequestEventId(), text(root, "requestEventId")), text(root, "reason"), p.patientPhone(), p.expiresAt(), now);
            }
        } else if ("AppointmentCancelled".equals(eventType)) {
            Long reservationId = root.hasNonNull("reservationId") ? root.get("reservationId").asLong() : p.reservationId();
            updated = withStatus(p, AppointmentProcessStatus.CANCELLED,
                    reservationId, valueOr(p.lastRequestEventId(), text(root, "requestEventId")), text(root, "reason"), p.patientPhone(), p.expiresAt(), now);
        } else {
            // unknown event type: ignore state change but mark processed to avoid endless retries
        }

        if (updated != p) {
            processRepository.save(updated);
        }
        processedEventPort.markProcessed(eventId, eventType, reservationProcessId);
    }

    private AppointmentProcess withStatus(AppointmentProcess p, AppointmentProcessStatus status,
                                          Long reservationId, String requestEventId, String reason,
                                          String phone, Instant expiresAt, Instant now) {
        return new AppointmentProcess(
                p.id(), p.userId(), p.externalPatientId(), p.professionalId(),
                p.appointmentDate(), p.startTime(), p.endTime(), p.holdId(),
                p.reservationProcessId(), reservationId, status, expiresAt,
                p.patientFirstName(), p.patientLastName(), phone,
                requestEventId, reason, p.createdAt(), now
        );
    }

    private String text(JsonNode root, String field) {
        JsonNode node = root.get(field);
        return node == null || node.isNull() ? null : node.asText();
    }

    private String valueOr(String current, String incoming) {
        return incoming != null && !incoming.isBlank() ? incoming : current;
    }

    private Instant parseInstantOr(String value, Instant fallback) {
        if (value == null || value.isBlank()) return fallback;
        try {
            return Instant.parse(value);
        } catch (RuntimeException ex) {
            return fallback;
        }
    }
}
