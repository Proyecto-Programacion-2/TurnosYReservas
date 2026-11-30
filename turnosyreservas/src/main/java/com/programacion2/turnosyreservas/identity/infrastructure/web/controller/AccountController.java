package com.programacion2.turnosyreservas.identity.infrastructure.web.controller;

import com.programacion2.turnosyreservas.identity.application.exception.UserAlreadyExistsException;
import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.in.RegisterUserUseCase;
import com.programacion2.turnosyreservas.identity.infrastructure.web.dto.RegisterRequest;
import com.programacion2.turnosyreservas.identity.infrastructure.web.dto.UserResponse;
import com.programacion2.turnosyreservas.identity.infrastructure.web.mapper.IdentityWebMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AccountController {

    private static final Logger log = LoggerFactory.getLogger(AccountController.class);

    private final RegisterUserUseCase registerUserUseCase;
    private final IdentityWebMapper mapper;

    public AccountController(RegisterUserUseCase registerUserUseCase, IdentityWebMapper mapper) {
        this.registerUserUseCase = registerUserUseCase;
        this.mapper = mapper;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        AppUser user = registerUserUseCase.register(mapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(user));
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    ResponseEntity<Void> userAlreadyExists(UserAlreadyExistsException ex) {
        log.debug("Registration rejected: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
}
