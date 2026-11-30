package com.programacion2.turnosyreservas.identity.domain.ports.out;

public interface PasswordHasherPort {
    String hash(String rawPassword);

    boolean matches(String rawPassword, String hashedPassword);
}
