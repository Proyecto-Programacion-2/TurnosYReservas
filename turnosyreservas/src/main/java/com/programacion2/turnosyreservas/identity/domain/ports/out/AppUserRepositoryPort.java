package com.programacion2.turnosyreservas.identity.domain.ports.out;

import com.programacion2.turnosyreservas.identity.domain.model.AppUser;

import java.util.Optional;

public interface AppUserRepositoryPort {
    boolean existsByLogin(String login);

    boolean existsByEmail(String email);

    AppUser save(AppUser user);

    Optional<AppUser> findByLogin(String login);
}
