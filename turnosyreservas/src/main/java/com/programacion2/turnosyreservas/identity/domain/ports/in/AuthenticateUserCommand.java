package com.programacion2.turnosyreservas.identity.domain.ports.in;

public record AuthenticateUserCommand(String login, String password) {
}
