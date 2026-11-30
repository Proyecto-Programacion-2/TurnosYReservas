package com.programacion2.turnosyreservas.shared.infrastructure.config;

import com.programacion2.turnosyreservas.shared.infrastructure.security.JwtUserProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(JwtUserProperties.class)
public class SecurityPropertiesConfig {
}
