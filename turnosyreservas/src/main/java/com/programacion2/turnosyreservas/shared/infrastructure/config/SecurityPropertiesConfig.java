package com.programacion2.turnosyreservas.shared.infrastructure.config;

import com.programacion2.turnosyreservas.shared.infrastructure.security.InternalJwtProperties;
import com.programacion2.turnosyreservas.shared.infrastructure.security.JwtUserProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({JwtUserProperties.class, InternalJwtProperties.class, CatalogServiceProperties.class, IntegrationProperties.class})
public class SecurityPropertiesConfig {
}
