package com.caminomortal.auth.service;

import com.caminomortal.auth.api.dto.AuthResponse;
import com.caminomortal.auth.api.dto.LoginRequest;
import com.caminomortal.auth.api.dto.RegisterRequest;
import com.caminomortal.auth.domain.UserAccount;
import com.caminomortal.auth.repository.UserAccountRepository;
import com.caminomortal.common.exception.UsernameTakenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserAccountRepository repository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtService jwtService =
            new JwtService("clave-secreta-de-prueba-con-mas-de-256-bits-camino-mortal", 3_600_000L);

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(repository, encoder, jwtService);
    }

    @Test
    void registerCreatesUserAndReturnsToken() {
        when(repository.existsByUsername("valentina")).thenReturn(false);

        AuthResponse response = authService.register(new RegisterRequest("valentina", "secreta1"));

        assertThat(response.username()).isEqualTo("valentina");
        assertThat(response.token()).isNotBlank();
        verify(repository).save(any(UserAccount.class));
    }

    @Test
    void registerRejectsDuplicateUsername() {
        when(repository.existsByUsername("valentina")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("valentina", "secreta1")))
                .isInstanceOf(UsernameTakenException.class);
    }

    @Test
    void loginSucceedsWithCorrectPassword() {
        UserAccount user = new UserAccount("valentina", encoder.encode("secreta1"));
        when(repository.findByUsername("valentina")).thenReturn(Optional.of(user));

        AuthResponse response = authService.login(new LoginRequest("valentina", "secreta1"));

        assertThat(response.token()).isNotBlank();
        assertThat(jwtService.extractUsername(response.token())).isEqualTo("valentina");
    }

    @Test
    void loginFailsWithWrongPassword() {
        UserAccount user = new UserAccount("valentina", encoder.encode("secreta1"));
        when(repository.findByUsername("valentina")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(new LoginRequest("valentina", "incorrecta")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void loginFailsWhenUserNotFound() {
        when(repository.findByUsername("fantasma")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("fantasma", "secreta1")))
                .isInstanceOf(BadCredentialsException.class);
    }
}
