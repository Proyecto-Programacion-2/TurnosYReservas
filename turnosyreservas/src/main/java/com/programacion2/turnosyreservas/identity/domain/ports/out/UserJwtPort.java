package com.programacion2.turnosyreservas.identity.domain.ports.out;

import com.programacion2.turnosyreservas.identity.domain.model.AppUser;

public interface UserJwtPort {
    String generateToken(AppUser user);
}
