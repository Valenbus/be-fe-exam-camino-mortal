package com.caminomortal.auth.service;

import com.caminomortal.auth.api.dto.AuthResponse;
import com.caminomortal.auth.api.dto.LoginRequest;
import com.caminomortal.auth.api.dto.RegisterRequest;
import com.caminomortal.auth.domain.UserAccount;
import com.caminomortal.auth.repository.UserAccountRepository;
import com.caminomortal.common.exception.UsernameTakenException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Logica de registro e inicio de sesion.
 *
 * <p>Las contraseñas se guardan hasheadas con BCrypt. Tras un registro o login
 * exitoso se entrega un token JWT para autenticar las siguientes peticiones.</p>
 */
@Service
public class AuthService {

    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserAccountRepository repository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Registra un nuevo usuario con nombre unico y contraseña hasheada.
     *
     * @param request datos de registro
     * @return token y nombre de usuario
     * @throws UsernameTakenException si el nombre ya esta en uso
     */
    public AuthResponse register(RegisterRequest request) {
        if (repository.existsByUsername(request.username())) {
            throw new UsernameTakenException("El nombre de usuario ya esta en uso: " + request.username());
        }
        UserAccount user = new UserAccount(request.username(), passwordEncoder.encode(request.password()));
        repository.save(user);
        return new AuthResponse(jwtService.generateToken(user.getUsername()), user.getUsername());
    }

    /**
     * Inicia sesion validando las credenciales.
     *
     * @param request datos de inicio de sesion
     * @return token y nombre de usuario
     * @throws BadCredentialsException si el usuario no existe o la contraseña no coincide
     */
    public AuthResponse login(LoginRequest request) {
        UserAccount user = repository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Usuario o contraseña incorrectos."));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Usuario o contraseña incorrectos.");
        }
        return new AuthResponse(jwtService.generateToken(user.getUsername()), user.getUsername());
    }
}
