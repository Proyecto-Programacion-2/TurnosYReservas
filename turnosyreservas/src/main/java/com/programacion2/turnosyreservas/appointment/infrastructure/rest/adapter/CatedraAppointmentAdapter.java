package com.programacion2.turnosyreservas.appointment.infrastructure.rest.adapter;

import com.programacion2.turnosyreservas.appointment.application.exception.AppointmentConflictException;
import com.programacion2.turnosyreservas.appointment.application.exception.CatedraContractException;
import com.programacion2.turnosyreservas.appointment.application.exception.CatedraUnavailableException;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.CatedraAppointmentPort;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.CancelRequest;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.CancelResponse;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.ConfirmHoldRequest;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.ConfirmHoldResponse;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.HoldRequest;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.HoldResponse;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.ProblemResponse;
import com.programacion2.turnosyreservas.shared.infrastructure.config.CatedraProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class CatedraAppointmentAdapter implements CatedraAppointmentPort {

    private final RestClient restClient;

    public CatedraAppointmentAdapter(CatedraProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(properties.connectTimeout()).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());
        this.restClient = RestClient.builder()
                .baseUrl(stripTrailingSlashes(properties.baseUrl()))
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.jwt())
                .build();
    }

    @Override
    public HoldResult createHold(long professionalId, LocalDate date, LocalTime startTime, String externalPatientId) {
        try {
            HoldResponse response = restClient.post()
                    .uri("/api/appointment-holds")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(new HoldRequest(professionalId, date.toString(), startTime.toString(), externalPatientId))
                    .retrieve()
                    .body(HoldResponse.class);
            if (response == null) throw new CatedraContractException("Catedra hold response is null");
            return new HoldResult(response.holdId(), response.reservationProcessId(), response.status(), parseInstant(response.expiresAt(), "expiresAt"));
        } catch (RestClientResponseException ex) {
            String code = extractCode(ex);
            if (ex.getStatusCode().value() == 409) {
                throw new AppointmentConflictException(code != null ? code : "SLOT_CONFLICT",
                        "Slot conflict, refresh availability before retrying");
            }
            throw new CatedraContractException("Catedra hold failed with HTTP " + ex.getStatusCode().value() + suffix(code), ex);
        } catch (ResourceAccessException ex) {
            throw new CatedraUnavailableException("Catedra hold could not reach server", ex);
        } catch (RestClientException ex) {
            throw new CatedraContractException("Catedra hold request failed", ex);
        }
    }

    @Override
    public ConfirmResult confirmHold(String holdId, String externalPatientId, String patientFirstName, String patientLastName) {
        try {
            ConfirmHoldResponse response = restClient.post()
                    .uri("/api/appointment-holds/{holdId}/confirm", holdId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(new ConfirmHoldRequest(externalPatientId, patientFirstName, patientLastName))
                    .retrieve()
                    .body(ConfirmHoldResponse.class);
            if (response == null) throw new CatedraContractException("Catedra confirm response is null");
            return new ConfirmResult(response.reservationProcessId(), response.status(), parseInstant(response.expiresAt(), "expiresAt"));
        } catch (RestClientResponseException ex) {
            String code = extractCode(ex);
            if (ex.getStatusCode().value() == 409) {
                throw new AppointmentConflictException(code != null ? code : "CONFLICT", "Confirm conflict: " + code);
            }
            throw new CatedraContractException("Catedra confirm failed with HTTP " + ex.getStatusCode().value() + suffix(code), ex);
        } catch (ResourceAccessException ex) {
            throw new CatedraUnavailableException("Catedra confirm could not reach server", ex);
        } catch (RestClientException ex) {
            throw new CatedraContractException("Catedra confirm request failed", ex);
        }
    }

    @Override
    public CancelResult cancel(String reservationProcessId, String reason) {
        try {
            CancelResponse response = restClient.post()
                    .uri("/api/appointments/{reservationProcessId}/cancel", reservationProcessId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(reason == null || reason.isBlank() ? null : new CancelRequest(reason))
                    .retrieve()
                    .body(CancelResponse.class);
            if (response == null) throw new CatedraContractException("Catedra cancel response is null");
            return new CancelResult(response.reservationId(), response.reservationProcessId(), response.status(), parseInstant(response.cancelledAt(), "cancelledAt"));
        } catch (RestClientResponseException ex) {
            String code = extractCode(ex);
            if (ex.getStatusCode().value() == 409) {
                throw new AppointmentConflictException(code != null ? code : "CONFLICT", "Cancel conflict: " + code);
            }
            throw new CatedraContractException("Catedra cancel failed with HTTP " + ex.getStatusCode().value() + suffix(code), ex);
        } catch (ResourceAccessException ex) {
            throw new CatedraUnavailableException("Catedra cancel could not reach server", ex);
        } catch (RestClientException ex) {
            throw new CatedraContractException("Catedra cancel request failed", ex);
        }
    }

    private Instant parseInstant(String value, String field) {
        if (value == null || value.isBlank()) return null;
        try {
            return Instant.parse(value);
        } catch (RuntimeException ex) {
            throw new CatedraContractException("Catedra response field '" + field + "' is invalid", ex);
        }
    }

    private String extractCode(RestClientResponseException ex) {
        try {
            ProblemResponse problem = ex.getResponseBodyAs(ProblemResponse.class);
            return problem != null ? problem.code() : null;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static String suffix(String code) {
        return code != null ? " (" + code + ")" : "";
    }

    private static String stripTrailingSlashes(String baseUrl) {
        String normalized = baseUrl.trim();
        while (normalized.endsWith("/")) normalized = normalized.substring(0, normalized.length() - 1);
        return normalized;
    }
}
