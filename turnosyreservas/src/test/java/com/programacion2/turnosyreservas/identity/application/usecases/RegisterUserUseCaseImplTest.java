package com.programacion2.turnosyreservas.identity.application.usecases;

import com.programacion2.turnosyreservas.identity.application.exception.UserAlreadyExistsException;
import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.in.RegisterUserCommand;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import com.programacion2.turnosyreservas.identity.domain.ports.out.PasswordHasherPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterUserUseCaseImplTest {

    @Mock
    private AppUserRepositoryPort userRepository;
    @Mock
    private PasswordHasherPort passwordHasher;

    private RegisterUserUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegisterUserUseCaseImpl(userRepository, passwordHasher);
    }

    @Test
    void registerNormalizesDataAndCreatesActiveUser() {
        when(userRepository.existsByLogin("jdoe")).thenReturn(false);
        when(userRepository.existsByEmail("jdoe@example.com")).thenReturn(false);
        when(passwordHasher.hash("secret123")).thenReturn("hashed");
        when(userRepository.save(any(AppUser.class))).thenAnswer(invocation -> {
            AppUser user = invocation.getArgument(0);
            return new AppUser(1L, user.login(), user.passwordHash(), user.firstName(), user.lastName(),
                    user.email(), user.imageUrl(), user.langKey(), user.activated(), user.externalPatientId(),
                    user.authorities(), user.createdBy(), user.createdDate(), user.lastModifiedBy(), user.lastModifiedDate());
        });

        RegisterUserCommand command = new RegisterUserCommand(
                "  JDOE  ", "secret123", " John ", " Doe ", "  JDOE@EXAMPLE.COM ", "  ", "  "
        );

        AppUser saved = useCase.register(command);

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        AppUser toSave = captor.getValue();

        assertThat(toSave.login()).isEqualTo("jdoe");
        assertThat(toSave.email()).isEqualTo("jdoe@example.com");
        assertThat(toSave.imageUrl()).isNull();
        assertThat(toSave.langKey()).isEqualTo("es");
        assertThat(toSave.activated()).isTrue();
        assertThat(toSave.passwordHash()).isEqualTo("hashed");
        assertThat(toSave.externalPatientId()).isInstanceOf(UUID.class);
        assertThat(toSave.authorities()).containsExactly("ROLE_USER");
        assertThat(saved.id()).isEqualTo(1L);
    }

    @Test
    void registerRejectsDuplicateLogin() {
        when(userRepository.existsByLogin("jdoe")).thenReturn(true);
        RegisterUserCommand command = new RegisterUserCommand("jdoe", "secret123", "John", "Doe", null, null, "es");

        assertThatThrownBy(() -> useCase.register(command))
                .isInstanceOf(UserAlreadyExistsException.class);
    }
}
