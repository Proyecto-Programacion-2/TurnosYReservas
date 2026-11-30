package com.programacion2.turnosyreservas.shared.infrastructure.security;

public interface JwtTokenParser {
    String parseSubject(String token);
}
