package com.programacion2.turnosyreservas.identity.domain.model;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Usuario KMP del dominio de identidad. Modelo simple en esquema turnos,
 * compatible en campos observables con el usuario JHipster.
 */
public record AppUser(
        Long id,
        String login,
        String passwordHash,
        String firstName,
        String lastName,
        String email,
        String imageUrl,
        String langKey,
        boolean activated,
        UUID externalPatientId,
        Set<String> authorities,
        String createdBy,
        Instant createdDate,
        String lastModifiedBy,
        Instant lastModifiedDate
) {
    public AppUser {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("login is required");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("passwordHash is required");
        }
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("firstName is required");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("lastName is required");
        }
        if (langKey == null || langKey.isBlank()) {
            throw new IllegalArgumentException("langKey is required");
        }
        if (externalPatientId == null) {
            throw new IllegalArgumentException("externalPatientId is required");
        }
        authorities = authorities == null ? Set.of() : Set.copyOf(authorities);
    }
}
