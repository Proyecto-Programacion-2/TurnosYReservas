package com.programacion2.turnosyreservas.identity.application.usecases;

import com.programacion2.turnosyreservas.identity.application.exception.InvalidCredentialsException;
import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.in.AuthenticateUserCommand;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import com.programacion2.turnosyreservas.identity.domain.ports.out.PasswordHasherPort;
import com.programacion2.turnosyreservas.identity.domain.ports.out.UserJwtPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticateUserUseCaseImplTest {

    @Mock
    private AppUserRepositoryPort userRepository;
    @Mock
    private PasswordHasherPort passwordHasher;
    @Mock
    private UserJwtPort userJwtPort;

    private AuthenticateUserUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new AuthenticateUserUseCaseImpl(userRepository, passwordHasher, userJwtPort);
    }

    @Test
    void authenticateReturnsTokenForValidCredentials() {
        AppUser user = activeUser();
        when(userRepository.findByLogin("jdoe")).thenReturn(Optional.of(user));
        when(passwordHasher.matches("secret123", "hashed")).thenReturn(true);
        when(userJwtPort.generateToken(user)).thenReturn("jwt-token");

        String token = useCase.authenticate(new AuthenticateUserCommand(" JDOE ", "secret123"));

        assertThat(token).isEqualTo("jwt-token");
    }

    @Test
    void authenticateRejectsInvalidPassword() {
        AppUser user = activeUser();
        when(userRepository.findByLogin("jdoe")).thenReturn(Optional.of(user));
        when(passwordHasher.matches("bad", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> useCase.authenticate(new AuthenticateUserCommand("jdoe", "bad")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void authenticateRejectsUnknownUser() {
        when(userRepository.findByLogin("missing")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.authenticate(new AuthenticateUserCommand("missing", "secret123")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    private AppUser activeUser() {
        Instant now = Instant.now();
        return new AppUser(1L, "jdoe", "hashed", "John", "Doe", "jdoe@example.com", null, "es", true,
                UUID.randomUUID(), Set.of("ROLE_USER"), "system", now, "system", now);
    }
}
