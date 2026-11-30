package com.programacion2.turnosyreservas.identity.infrastructure.web.mapper;

import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.in.AuthenticateUserCommand;
import com.programacion2.turnosyreservas.identity.domain.ports.in.RegisterUserCommand;
import com.programacion2.turnosyreservas.identity.infrastructure.web.dto.AuthenticateRequest;
import com.programacion2.turnosyreservas.identity.infrastructure.web.dto.RegisterRequest;
import com.programacion2.turnosyreservas.identity.infrastructure.web.dto.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class IdentityWebMapper {

    public RegisterUserCommand toCommand(RegisterRequest request) {
        return new RegisterUserCommand(
                request.login(),
                request.password(),
                request.firstName(),
                request.lastName(),
                request.email(),
                request.imageUrl(),
                request.langKey()
        );
    }

    public AuthenticateUserCommand toCommand(AuthenticateRequest request) {
        return new AuthenticateUserCommand(request.username(), request.password());
    }

    public UserResponse toResponse(AppUser user) {
        return new UserResponse(
                user.id(),
                user.login(),
                user.firstName(),
                user.lastName(),
                user.email(),
                user.imageUrl(),
                user.activated(),
                user.langKey(),
                user.createdBy(),
                user.createdDate() == null ? null : user.createdDate().toString(),
                user.lastModifiedBy(),
                user.lastModifiedDate() == null ? null : user.lastModifiedDate().toString(),
                user.authorities()
        );
    }
}
