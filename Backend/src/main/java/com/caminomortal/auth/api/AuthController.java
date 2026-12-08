package com.caminomortal.auth.api;

import com.caminomortal.auth.api.dto.AuthResponse;
import com.caminomortal.auth.api.dto.LoginRequest;
import com.caminomortal.auth.api.dto.RegisterRequest;
import com.caminomortal.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de autenticacion: registro e inicio de sesion. Estas rutas son publicas
 * (no requieren token).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registra un nuevo usuario.
     *
     * @param request datos de registro
     * @return token y nombre de usuario
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    /**
     * Inicia sesion.
     *
     * @param request credenciales
     * @return token y nombre de usuario
     */
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
