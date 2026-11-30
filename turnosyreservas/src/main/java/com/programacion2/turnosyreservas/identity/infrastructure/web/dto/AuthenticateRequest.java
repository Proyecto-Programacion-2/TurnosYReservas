package com.programacion2.turnosyreservas.identity.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthenticateRequest(
        @NotBlank
        @Size(min = 1, max = 50)
        String username,

        @NotBlank
        @Size(min = 6, max = 100)
        String password
) {
}
