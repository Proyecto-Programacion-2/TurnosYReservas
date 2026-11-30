package com.programacion2.turnosyreservas.identity.infrastructure.persistence.adapter;

import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import com.programacion2.turnosyreservas.identity.infrastructure.persistence.entity.AppUserEntity;
import com.programacion2.turnosyreservas.identity.infrastructure.persistence.repository.AppUserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class JpaAppUserRepositoryAdapter implements AppUserRepositoryPort {

    private final AppUserJpaRepository repository;
    private final AppUserPersistenceMapper mapper;

    public JpaAppUserRepositoryAdapter(AppUserJpaRepository repository, AppUserPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public boolean existsByLogin(String login) {
        return repository.existsByLogin(login);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    public AppUser save(AppUser user) {
        AppUserEntity saved = repository.save(mapper.toEntity(user));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<AppUser> findByLogin(String login) {
        return repository.findByLogin(login).map(mapper::toDomain);
    }
}
