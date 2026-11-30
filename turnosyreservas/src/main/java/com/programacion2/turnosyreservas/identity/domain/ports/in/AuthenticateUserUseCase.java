package com.programacion2.turnosyreservas.identity.domain.ports.in;

public interface AuthenticateUserUseCase {
    String authenticate(AuthenticateUserCommand command);
}
