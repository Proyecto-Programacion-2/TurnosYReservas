package com.programacion2.turnosyreservas.shared.infrastructure.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "integration")
public record IntegrationProperties(
        @NotBlank String kafkaBootstrapServers,
        @NotBlank String kafkaConsumerGroupId,
        @NotBlank String kafkaAppointmentActionsTopic,
        @NotBlank String kafkaAppointmentPhoneTopic,
        String groupId
) {
}
