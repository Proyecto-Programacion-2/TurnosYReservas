package com.programacion2.turnosyreservas.identity.application.usecases;

import com.programacion2.turnosyreservas.identity.application.exception.UserAlreadyExistsException;
import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.in.RegisterUserCommand;
import com.programacion2.turnosyreservas.identity.domain.ports.in.RegisterUserUseCase;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import com.programacion2.turnosyreservas.identity.domain.ports.out.PasswordHasherPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class RegisterUserUseCaseImpl implements RegisterUserUseCase {

    private static final String DEFAULT_LANG_KEY = "es";
    private static final String ROLE_USER = "ROLE_USER";

    private final AppUserRepositoryPort userRepository;
    private final PasswordHasherPort passwordHasher;

    public RegisterUserUseCaseImpl(AppUserRepositoryPort userRepository, PasswordHasherPort passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional
    public AppUser register(RegisterUserCommand command) {
        String normalizedLogin = normalizeLogin(command.login());
        String normalizedEmail = normalizeEmail(command.email());
        String langKey = normalizeLangKey(command.langKey());

        if (userRepository.existsByLogin(normalizedLogin)) {
            throw new UserAlreadyExistsException("Login already in use");
        }
        if (normalizedEmail != null && userRepository.existsByEmail(normalizedEmail)) {
            throw new UserAlreadyExistsException("Email already in use");
        }

        Instant now = Instant.now();
        AppUser user = new AppUser(
                null,
                normalizedLogin,
                passwordHasher.hash(command.password()),
                command.firstName().trim(),
                command.lastName().trim(),
                normalizedEmail,
                normalizeOptional(command.imageUrl()),
                langKey,
                true,
                UUID.randomUUID(),
                Set.of(ROLE_USER),
                "system",
                now,
                "system",
                now
        );
        return userRepository.save(user);
    }

    private String normalizeLogin(String login) {
        return login == null ? null : login.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        String trimmed = email.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    private String normalizeLangKey(String langKey) {
        if (langKey == null || langKey.trim().isEmpty()) {
            return DEFAULT_LANG_KEY;
        }
        return langKey.trim();
    }

    private String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
