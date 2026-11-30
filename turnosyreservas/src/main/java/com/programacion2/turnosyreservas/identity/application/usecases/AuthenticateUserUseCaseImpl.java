package com.programacion2.turnosyreservas.identity.application.usecases;

import com.programacion2.turnosyreservas.identity.application.exception.InvalidCredentialsException;
import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.in.AuthenticateUserCommand;
import com.programacion2.turnosyreservas.identity.domain.ports.in.AuthenticateUserUseCase;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import com.programacion2.turnosyreservas.identity.domain.ports.out.PasswordHasherPort;
import com.programacion2.turnosyreservas.identity.domain.ports.out.UserJwtPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthenticateUserUseCaseImpl implements AuthenticateUserUseCase {

    private final AppUserRepositoryPort userRepository;
    private final PasswordHasherPort passwordHasher;
    private final UserJwtPort userJwtPort;

    public AuthenticateUserUseCaseImpl(AppUserRepositoryPort userRepository,
                                       PasswordHasherPort passwordHasher,
                                       UserJwtPort userJwtPort) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.userJwtPort = userJwtPort;
    }

    @Override
    @Transactional(readOnly = true)
    public String authenticate(AuthenticateUserCommand command) {
        String normalizedLogin = command.login() == null ? "" : command.login().trim().toLowerCase(Locale.ROOT);
        AppUser user = userRepository.findByLogin(normalizedLogin)
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.activated() || !passwordHasher.matches(command.password(), user.passwordHash())) {
            throw new InvalidCredentialsException();
        }
        return userJwtPort.generateToken(user);
    }
}
