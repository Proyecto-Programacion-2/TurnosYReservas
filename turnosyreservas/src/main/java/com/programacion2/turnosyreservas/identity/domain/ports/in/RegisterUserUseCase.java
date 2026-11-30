package com.programacion2.turnosyreservas.identity.domain.ports.in;

import com.programacion2.turnosyreservas.identity.domain.model.AppUser;

public interface RegisterUserUseCase {
    AppUser register(RegisterUserCommand command);
}
