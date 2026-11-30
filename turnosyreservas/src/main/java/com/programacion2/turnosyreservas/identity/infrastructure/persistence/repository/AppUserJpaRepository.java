package com.programacion2.turnosyreservas.identity.infrastructure.persistence.repository;

import com.programacion2.turnosyreservas.identity.infrastructure.persistence.entity.AppUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserJpaRepository extends JpaRepository<AppUserEntity, Long> {
    boolean existsByLogin(String login);

    boolean existsByEmail(String email);

    Optional<AppUserEntity> findByLogin(String login);
}
