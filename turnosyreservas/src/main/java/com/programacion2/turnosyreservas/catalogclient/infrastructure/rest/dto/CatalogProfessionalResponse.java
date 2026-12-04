package com.programacion2.turnosyreservas.catalogclient.infrastructure.rest.dto;

public record CatalogProfessionalResponse(long id, long categoryId, String firstName, String lastName, boolean enabled) {
}
