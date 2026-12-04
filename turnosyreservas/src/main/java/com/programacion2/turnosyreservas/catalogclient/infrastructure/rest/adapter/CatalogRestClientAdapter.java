package com.programacion2.turnosyreservas.catalogclient.infrastructure.rest.adapter;

import com.programacion2.turnosyreservas.catalogclient.application.exception.CatalogServiceException;
import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogCategory;
import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogProfessional;
import com.programacion2.turnosyreservas.catalogclient.domain.model.CatalogWeeklySchedule;
import com.programacion2.turnosyreservas.catalogclient.domain.ports.out.CatalogQueryPort;
import com.programacion2.turnosyreservas.catalogclient.infrastructure.rest.dto.CatalogCategoryResponse;
import com.programacion2.turnosyreservas.catalogclient.infrastructure.rest.dto.CatalogProfessionalResponse;
import com.programacion2.turnosyreservas.catalogclient.infrastructure.rest.dto.CatalogWeeklyScheduleResponse;
import com.programacion2.turnosyreservas.catalogclient.infrastructure.rest.mapper.CatalogClientMapper;
import com.programacion2.turnosyreservas.catalogclient.infrastructure.security.InternalServiceJwtAdapter;
import com.programacion2.turnosyreservas.shared.infrastructure.config.CatalogServiceProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.util.Arrays;
import java.util.List;

@Component
public class CatalogRestClientAdapter implements CatalogQueryPort {

    private final RestClient restClient;
    private final CatalogClientMapper mapper;
    private final InternalServiceJwtAdapter jwtAdapter;

    public CatalogRestClientAdapter(CatalogServiceProperties properties, CatalogClientMapper mapper, InternalServiceJwtAdapter jwtAdapter) {
        this.mapper = mapper;
        this.jwtAdapter = jwtAdapter;
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(properties.connectTimeout()).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());
        this.restClient = RestClient.builder()
                .baseUrl(stripTrailingSlashes(properties.baseUrl()))
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public List<CatalogCategory> categories() {
        try {
            CatalogCategoryResponse[] response = restClient.get()
                    .uri("/internal/catalog/categories")
                    .accept(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.AUTHORIZATION, bearer())
                    .retrieve()
                    .body(CatalogCategoryResponse[].class);
            if (response == null) throw new CatalogServiceException("Catalog categories response is null");
            return Arrays.stream(response).map(mapper::toDomain).toList();
        } catch (ResourceAccessException ex) {
            throw new CatalogServiceException("Catalog service unavailable", ex);
        } catch (RestClientException ex) {
            throw new CatalogServiceException("Catalog categories request failed", ex);
        }
    }

    @Override
    public List<CatalogProfessional> professionals(String name, Long categoryId, Long professionalId, Boolean enabled) {
        try {
            CatalogProfessionalResponse[] response = restClient.get()
                    .uri(uriBuilder -> {
                        var b = uriBuilder.path("/internal/catalog/professionals");
                        if (name != null) b.queryParam("name", name);
                        if (categoryId != null) b.queryParam("categoryId", categoryId);
                        if (professionalId != null) b.queryParam("professionalId", professionalId);
                        if (enabled != null) b.queryParam("enabled", enabled);
                        return b.build();
                    })
                    .accept(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.AUTHORIZATION, bearer())
                    .retrieve()
                    .body(CatalogProfessionalResponse[].class);
            if (response == null) throw new CatalogServiceException("Catalog professionals response is null");
            return Arrays.stream(response).map(mapper::toDomain).toList();
        } catch (ResourceAccessException ex) {
            throw new CatalogServiceException("Catalog service unavailable", ex);
        } catch (RestClientException ex) {
            throw new CatalogServiceException("Catalog professionals request failed", ex);
        }
    }

    @Override
    public List<CatalogWeeklySchedule> weeklySchedules(long professionalId) {
        try {
            CatalogWeeklyScheduleResponse[] response = restClient.get()
                    .uri("/internal/catalog/professionals/{professionalId}/weekly-schedules", professionalId)
                    .accept(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.AUTHORIZATION, bearer())
                    .retrieve()
                    .body(CatalogWeeklyScheduleResponse[].class);
            if (response == null) throw new CatalogServiceException("Catalog schedules response is null");
            return Arrays.stream(response).map(mapper::toDomain).toList();
        } catch (ResourceAccessException ex) {
            throw new CatalogServiceException("Catalog service unavailable", ex);
        } catch (RestClientException ex) {
            throw new CatalogServiceException("Catalog schedules request failed", ex);
        }
    }

    private String bearer() {
        return "Bearer " + jwtAdapter.generateToken();
    }

    private static String stripTrailingSlashes(String baseUrl) {
        String normalized = baseUrl.trim();
        while (normalized.endsWith("/")) normalized = normalized.substring(0, normalized.length() - 1);
        return normalized;
    }
}
