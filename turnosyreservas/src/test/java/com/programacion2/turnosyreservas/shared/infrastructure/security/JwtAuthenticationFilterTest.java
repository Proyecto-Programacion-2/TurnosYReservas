package com.programacion2.turnosyreservas.shared.infrastructure.security;

import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtTokenParser jwtTokenParser;
    @Mock
    private AppUserRepositoryPort userRepository;

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void loadsAuthoritiesFromDatabase() throws ServletException, IOException {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtTokenParser, userRepository);
        when(jwtTokenParser.parseSubject("token")).thenReturn("admin");
        when(userRepository.findByLogin("admin")).thenReturn(Optional.of(user("admin", Set.of("ROLE_USER", "ROLE_ADMIN"))));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
                .extracting("authority")
                .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    void ignoresInactiveUser() throws ServletException, IOException {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtTokenParser, userRepository);
        when(jwtTokenParser.parseSubject("token")).thenReturn("admin");
        AppUser inactive = new AppUser(1L, "admin", "hash", "A", "D", null, null, "es", false,
                UUID.randomUUID(), Set.of("ROLE_ADMIN"), "system", Instant.now(), "system", Instant.now());
        when(userRepository.findByLogin("admin")).thenReturn(Optional.of(inactive));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    private AppUser user(String login, Set<String> authorities) {
        Instant now = Instant.now();
        return new AppUser(1L, login, "hash", "A", "D", null, null, "es", true,
                UUID.randomUUID(), authorities, "system", now, "system", now);
    }
}
