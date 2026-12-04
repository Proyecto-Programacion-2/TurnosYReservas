package com.programacion2.turnosyreservas.catalogclient.infrastructure.security;

import com.programacion2.turnosyreservas.shared.infrastructure.security.InternalJwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class InternalServiceJwtAdapter {

    private final InternalJwtProperties properties;
    private final SecretKey key;

    public InternalServiceJwtAdapter(InternalJwtProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken() {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(properties.issuer())
                .audience().add(properties.audience()).and()
                .subject(properties.issuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.ttl())))
                .signWith(key)
                .compact();
    }
}
