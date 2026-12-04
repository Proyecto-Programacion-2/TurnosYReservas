package com.programacion2.turnosyreservas.shared.infrastructure.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Configuracion del cliente REST de la catedra, duplicada en este repo por PS §13.1.
 * El JWT tecnico se toma del .env y jamas se expone en toString/logs.
 */
@Validated
@ConfigurationProperties(prefix = "catedra")
public record CatedraProperties(
        @NotBlank String baseUrl,
        @NotBlank String jwt,
        @NotNull Duration connectTimeout,
        @NotNull Duration readTimeout
) {
    @Override
    public String toString() {
        return "CatedraProperties[baseUrl=" + baseUrl + ", jwt=***, connectTimeout="
                + connectTimeout + ", readTimeout=" + readTimeout + "]";
    }
}
