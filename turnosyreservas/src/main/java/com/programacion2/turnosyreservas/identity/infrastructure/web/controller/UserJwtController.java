package com.programacion2.turnosyreservas.identity.infrastructure.web.controller;

import com.programacion2.turnosyreservas.identity.application.exception.InvalidCredentialsException;
import com.programacion2.turnosyreservas.identity.domain.ports.in.AuthenticateUserUseCase;
import com.programacion2.turnosyreservas.identity.infrastructure.web.dto.AuthenticateRequest;
import com.programacion2.turnosyreservas.identity.infrastructure.web.dto.JwtTokenResponse;
import com.programacion2.turnosyreservas.identity.infrastructure.web.mapper.IdentityWebMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserJwtController {

    private final AuthenticateUserUseCase authenticateUserUseCase;
    private final IdentityWebMapper mapper;

    public UserJwtController(AuthenticateUserUseCase authenticateUserUseCase, IdentityWebMapper mapper) {
        this.authenticateUserUseCase = authenticateUserUseCase;
        this.mapper = mapper;
    }

    @PostMapping("/authenticate")
    public ResponseEntity<JwtTokenResponse> authenticate(@Valid @RequestBody AuthenticateRequest request) {
        String token = authenticateUserUseCase.authenticate(mapper.toCommand(request));
        return ResponseEntity.ok(new JwtTokenResponse(token));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<Void> invalidCredentials() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
