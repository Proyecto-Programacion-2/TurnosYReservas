package com.programacion2.turnosyreservas.identity.infrastructure.web.dto;

import java.util.Set;

public record UserResponse(
        Long id,
        String login,
        String firstName,
        String lastName,
        String email,
        String imageUrl,
        boolean activated,
        String langKey,
        String createdBy,
        String createdDate,
        String lastModifiedBy,
        String lastModifiedDate,
        Set<String> authorities
) {
}
