package com.programacion2.turnosyreservas.shared.infrastructure.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "security.jwt.user")
public record JwtUserProperties(
        @NotBlank String secret,
        @NotNull Duration ttl
) {
    @Override
    public String toString() {
        return "JwtUserProperties[secret=***, ttl=" + ttl + "]";
    }
}
