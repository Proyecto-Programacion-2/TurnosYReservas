package com.programacion2.turnosyreservas.identity.infrastructure.persistence.adapter;

import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.infrastructure.persistence.entity.AppUserEntity;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
public class AppUserPersistenceMapper {

    public AppUserEntity toEntity(AppUser user) {
        AppUserEntity entity = new AppUserEntity();
        entity.setId(user.id());
        entity.setLogin(user.login());
        entity.setPasswordHash(user.passwordHash());
        entity.setFirstName(user.firstName());
        entity.setLastName(user.lastName());
        entity.setEmail(user.email());
        entity.setImageUrl(user.imageUrl());
        entity.setLangKey(user.langKey());
        entity.setActivated(user.activated());
        entity.setExternalPatientId(user.externalPatientId());
        entity.setAuthorities(new HashSet<>(user.authorities()));
        entity.setCreatedBy(user.createdBy());
        entity.setCreatedDate(user.createdDate());
        entity.setLastModifiedBy(user.lastModifiedBy());
        entity.setLastModifiedDate(user.lastModifiedDate());
        return entity;
    }

    public AppUser toDomain(AppUserEntity entity) {
        return new AppUser(
                entity.getId(),
                entity.getLogin(),
                entity.getPasswordHash(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail(),
                entity.getImageUrl(),
                entity.getLangKey(),
                entity.isActivated(),
                entity.getExternalPatientId(),
                entity.getAuthorities(),
                entity.getCreatedBy(),
                entity.getCreatedDate(),
                entity.getLastModifiedBy(),
                entity.getLastModifiedDate()
        );
    }
}
