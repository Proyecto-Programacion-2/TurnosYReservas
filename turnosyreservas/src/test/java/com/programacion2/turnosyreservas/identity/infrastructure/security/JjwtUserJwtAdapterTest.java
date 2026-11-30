package com.programacion2.turnosyreservas.identity.infrastructure.security;

import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.shared.infrastructure.security.JjwtUserJwtAdapter;
import com.programacion2.turnosyreservas.shared.infrastructure.security.JwtUserProperties;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JjwtUserJwtAdapterTest {

    @Test
    void generatesAndParsesSubject() {
        JwtUserProperties properties = new JwtUserProperties("test-secret-test-secret-test-secret-32", Duration.ofDays(7));
        JjwtUserJwtAdapter adapter = new JjwtUserJwtAdapter(properties);
        Instant now = Instant.now();
        AppUser user = new AppUser(1L, "jdoe", "hashed", "John", "Doe", null, null, "es", true,
                UUID.randomUUID(), Set.of("ROLE_USER"), "system", now, "system", now);

        String token = adapter.generateToken(user);

        assertThat(token).isNotBlank();
        assertThat(adapter.parseSubject(token)).isEqualTo("jdoe");
    }
}
