package com.programacion2.turnosyreservas.appointment.infrastructure.rest.adapter;

import com.programacion2.turnosyreservas.appointment.application.exception.CatedraContractException;
import com.programacion2.turnosyreservas.appointment.application.exception.CatedraUnavailableException;
import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentOccupancies;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.CatedraOccupanciesPort;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.AppointmentOccupanciesResponse;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.dto.ProblemResponse;
import com.programacion2.turnosyreservas.appointment.infrastructure.rest.mapper.OccupanciesMapper;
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
import java.time.LocalDate;

@Component
public class CatedraOccupanciesAdapter implements CatedraOccupanciesPort {

    private static final String OCCUPANCIES_PATH = "/api/appointment-occupancies";

    private final RestClient restClient;
    private final OccupanciesMapper mapper;

    public CatedraOccupanciesAdapter(CatedraProperties properties, OccupanciesMapper mapper) {
        this.mapper = mapper;
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.connectTimeout())
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());
        this.restClient = RestClient.builder()
                .baseUrl(stripTrailingSlashes(properties.baseUrl()))
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.jwt())
                .build();
    }

    @Override
    public AppointmentOccupancies fetch(long professionalId, LocalDate from, LocalDate to) {
        try {
            AppointmentOccupanciesResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(OCCUPANCIES_PATH)
                            .queryParam("professionalId", professionalId)
                            .queryParam("from", from)
                            .queryParam("to", to)
                            .build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(AppointmentOccupanciesResponse.class);
            return mapper.toDomain(response);
        } catch (RestClientResponseException ex) {
            String code = extractCode(ex);
            throw new CatedraContractException(
                    "Catedra occupancies request failed with HTTP " + ex.getStatusCode().value()
                            + (code != null ? " (" + code + ")" : ""), ex);
        } catch (ResourceAccessException ex) {
            throw new CatedraUnavailableException(
                    "Catedra occupancies request could not reach the server (timeout or connection error)", ex);
        } catch (RestClientException ex) {
            throw new CatedraContractException("Catedra occupancies request failed", ex);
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

    private static String stripTrailingSlashes(String baseUrl) {
        String normalized = baseUrl.trim();
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }
}
