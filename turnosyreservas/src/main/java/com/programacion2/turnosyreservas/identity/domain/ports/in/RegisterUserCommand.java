package com.programacion2.turnosyreservas.identity.domain.ports.in;

public record RegisterUserCommand(
        String login,
        String password,
        String firstName,
        String lastName,
        String email,
        String imageUrl,
        String langKey
) {
}
