package com.programacion2.turnosyreservas.shared.infrastructure.security;

import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenParser jwtTokenParser;
    private final AppUserRepositoryPort userRepository;

    public JwtAuthenticationFilter(JwtTokenParser jwtTokenParser, AppUserRepositoryPort userRepository) {
        this.jwtTokenParser = jwtTokenParser;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            String token = header.substring(BEARER_PREFIX.length());
            try {
                String subject = jwtTokenParser.parseSubject(token);
                if (subject != null && !subject.isBlank() && SecurityContextHolder.getContext().getAuthentication() == null) {
                    userRepository.findByLogin(subject)
                            .filter(AppUser::activated)
                            .ifPresent(user -> {
                                List<SimpleGrantedAuthority> authorities = user.authorities().stream()
                                        .map(SimpleGrantedAuthority::new)
                                        .toList();
                                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                        user.login(),
                                        null,
                                        authorities
                                );
                                SecurityContextHolder.getContext().setAuthentication(authentication);
                            });
                }
            } catch (RuntimeException ex) {
                log.debug("Invalid JWT token: {}", ex.getClass().getSimpleName());
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}
