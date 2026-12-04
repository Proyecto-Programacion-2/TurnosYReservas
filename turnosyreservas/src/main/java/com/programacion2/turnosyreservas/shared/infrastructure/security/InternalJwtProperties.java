package com.programacion2.turnosyreservas.shared.infrastructure.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "security.jwt.internal")
public record InternalJwtProperties(
        @NotBlank String secret,
        @NotNull Duration ttl,
        @NotBlank String issuer,
        @NotBlank String audience
) {
    @Override
    public String toString() {
        return "InternalJwtProperties[secret=***, ttl=" + ttl + ", issuer=" + issuer + ", audience=" + audience + "]";
    }
}
